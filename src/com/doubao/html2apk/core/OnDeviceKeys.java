package com.doubao.html2apk.core;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.KeyStore;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.cert.Certificate;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.spec.PKCS8EncodedKeySpec;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.Locale;
import java.util.TimeZone;

/**
 * 运行时签名身份：按包名在本机生成并缓存密钥对与自签名证书。
 *
 * 同一个包名复用同一套密钥，因此重新生成仍然可以覆盖升级；
 * 不同包名各自独立，不再出现“所有人共用一把私钥”的问题。
 *
 * 支持把全部包名的签名身份导出为受密码保护的 PKCS12，并在换机后导入恢复。
 */
public final class OnDeviceKeys {

    public static final class Identity {
        public final PrivateKey key;
        public final X509Certificate cert;

        Identity(PrivateKey key, X509Certificate cert) {
            this.key = key;
            this.cert = cert;
        }
    }

    private static final String DNAME = "HTML2APK OnDevice";
    private static final String SIG_ALG_OID = "1.2.840.113549.1.1.11"; // sha256WithRSAEncryption

    private OnDeviceKeys() {
    }

    public static Identity getOrCreate(File dir, String pkg) throws Exception {
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new java.io.IOException("无法创建密钥目录：" + dir);
        }
        String base = safe(pkg);
        File keyFile = new File(dir, base + ".pk8");
        File certFile = new File(dir, base + ".crt");
        if (keyFile.isFile() && certFile.isFile()) {
            PrivateKey key = KeyFactory.getInstance("RSA")
                    .generatePrivate(new PKCS8EncodedKeySpec(read(keyFile)));
            X509Certificate cert = parse(read(certFile));
            return new Identity(key, cert);
        }

        KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
        kpg.initialize(2048, new SecureRandom());
        KeyPair pair = kpg.generateKeyPair();

        byte[] tbs = buildTbs(pair);
        Signature signer = Signature.getInstance("SHA256withRSA");
        signer.initSign(pair.getPrivate());
        signer.update(tbs);
        byte[] certDer = der(0x30, concat(tbs, algorithmId(), bitString(signer.sign())));

        write(keyFile, pair.getPrivate().getEncoded());
        write(certFile, certDer);
        return new Identity(pair.getPrivate(), parse(certDer));
    }

    /** 目录下是否已有完整的密钥/证书对。 */
    public static boolean hasIdentities(File dir) {
        File[] files = dir.listFiles();
        if (files == null) return false;
        for (File f : files) {
            String name = f.getName();
            if (name.endsWith(".pk8") && name.length() > 4
                    && new File(dir, name.substring(0, name.length() - 4) + ".crt").isFile()) {
                return true;
            }
        }
        return false;
    }

    /**
     * 把目录下全部包名身份导出为受密码保护的 PKCS12。
     *
     * @return 导出的条目数；0 表示没有可导出的密钥
     */
    public static int exportPkcs12(File dir, OutputStream out, char[] password) throws Exception {
        File[] files = dir.listFiles();
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(null, null);
        int count = 0;
        if (files != null) {
            for (File keyFile : files) {
                String name = keyFile.getName();
                if (!name.endsWith(".pk8") || name.length() <= 4) continue;
                String base = name.substring(0, name.length() - 4);
                File certFile = new File(dir, base + ".crt");
                if (!certFile.isFile()) continue;
                PrivateKey key = KeyFactory.getInstance("RSA")
                        .generatePrivate(new PKCS8EncodedKeySpec(read(keyFile)));
                X509Certificate cert = parse(read(certFile));
                ks.setKeyEntry(base, key, password, new Certificate[]{cert});
                count++;
            }
        }
        if (count == 0) return 0;
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        ks.store(buf, password);
        out.write(buf.toByteArray());
        out.flush();
        return count;
    }

    /**
     * 从 PKCS12 恢复全部 RSA 密钥条目；同名条目会覆盖现有文件。
     *
     * @return 导入的条目数；0 表示没有可用密钥
     */
    public static int importPkcs12(File dir, InputStream in, char[] password) throws Exception {
        if (!dir.isDirectory() && !dir.mkdirs()) {
            throw new java.io.IOException("无法创建密钥目录：" + dir);
        }
        KeyStore ks = KeyStore.getInstance("PKCS12");
        ks.load(in, password);
        int count = 0;
        Enumeration<String> aliases = ks.aliases();
        while (aliases.hasMoreElements()) {
            String alias = aliases.nextElement();
            if (!ks.isKeyEntry(alias)) continue;
            Key key = ks.getKey(alias, password);
            if (!(key instanceof PrivateKey) || !"RSA".equals(key.getAlgorithm())) continue;
            Certificate[] chain = ks.getCertificateChain(alias);
            if (chain == null || chain.length == 0) continue;
            if (!(chain[0] instanceof X509Certificate)) continue;
            String base = safe(alias);
            if (base.length() == 0) continue;
            byte[] keyDer = key.getEncoded();
            byte[] certDer = chain[0].getEncoded();
            if (keyDer == null || certDer == null) continue;
            write(new File(dir, base + ".pk8"), keyDer);
            write(new File(dir, base + ".crt"), certDer);
            count++;
        }
        return count;
    }

    private static byte[] buildTbs(KeyPair pair) {
        Date notBefore = new Date(System.currentTimeMillis() - 24L * 3600 * 1000);
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.set(2049, Calendar.DECEMBER, 31, 23, 59, 59);
        c.set(Calendar.MILLISECOND, 0);
        Date notAfter = c.getTime();

        byte[] serial = integer(new BigInteger(63, new SecureRandom()).add(BigInteger.ONE));
        return der(0x30, concat(
                der(0xA0, integer(2)),                 // version v3
                serial,
                algorithmId(),
                name(DNAME),
                der(0x30, concat(utcTime(notBefore), utcTime(notAfter))),
                name(DNAME),
                pair.getPublic().getEncoded()          // SubjectPublicKeyInfo（已是 DER）
        ));
    }

    private static X509Certificate parse(byte[] der) throws Exception {
        CertificateFactory cf = CertificateFactory.getInstance("X.509");
        return (X509Certificate) cf.generateCertificate(new ByteArrayInputStream(der));
    }

    private static byte[] algorithmId() {
        return der(0x30, concat(oid(SIG_ALG_OID), der(0x05, new byte[0])));
    }

    private static byte[] name(String cn) {
        return der(0x30, der(0x31, der(0x30, concat(oid("2.5.4.3"), utf8(cn)))));
    }

    private static byte[] utcTime(Date date) {
        SimpleDateFormat f = new SimpleDateFormat("yyMMddHHmmss'Z'", Locale.US);
        f.setTimeZone(TimeZone.getTimeZone("UTC"));
        return der(0x17, f.format(date).getBytes(StandardCharsets.US_ASCII));
    }

    private static byte[] integer(BigInteger v) {
        return der(0x02, v.toByteArray());
    }

    private static byte[] integer(int v) {
        return integer(BigInteger.valueOf(v));
    }

    private static byte[] utf8(String s) {
        return der(0x0C, s.getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] bitString(byte[] value) {
        return der(0x03, concat(new byte[]{0}, value));
    }

    private static byte[] oid(String dotted) {
        String[] parts = dotted.split("\\.");
        ByteArrayOutputStream body = new ByteArrayOutputStream();
        body.write(Integer.parseInt(parts[0]) * 40 + Integer.parseInt(parts[1]));
        for (int i = 2; i < parts.length; i++) {
            long v = Long.parseLong(parts[i]);
            int len = 1;
            for (long t = v >> 7; t > 0; t >>= 7) len++;
            for (int j = len - 1; j >= 0; j--) {
                int b = (int) ((v >> (7 * j)) & 0x7F);
                if (j > 0) b |= 0x80;
                body.write(b);
            }
        }
        return der(0x06, body.toByteArray());
    }

    private static byte[] der(int tag, byte[] value) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(tag);
        int n = value.length;
        if (n < 0x80) {
            out.write(n);
        } else if (n <= 0xFF) {
            out.write(0x81);
            out.write(n);
        } else if (n <= 0xFFFF) {
            out.write(0x82);
            out.write(n >> 8);
            out.write(n);
        } else {
            out.write(0x83);
            out.write(n >> 16);
            out.write(n >> 8);
            out.write(n);
        }
        out.write(value, 0, n);
        return out.toByteArray();
    }

    private static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] p : parts) out.write(p, 0, p.length);
        return out.toByteArray();
    }

    private static String safe(String s) {
        return s.replaceAll("[^A-Za-z0-9._-]", "_");
    }

    private static byte[] read(File f) throws java.io.IOException {
        FileInputStream in = new FileInputStream(f);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toByteArray();
        } finally {
            in.close();
        }
    }

    private static void write(File f, byte[] data) throws java.io.IOException {
        File tmp = new File(f.getParentFile(), f.getName() + ".tmp");
        FileOutputStream out = new FileOutputStream(tmp);
        try {
            out.write(data);
        } finally {
            out.close();
        }
        if (!tmp.renameTo(f)) {
            tmp.delete();
            throw new java.io.IOException("写入失败：" + f);
        }
    }
}
