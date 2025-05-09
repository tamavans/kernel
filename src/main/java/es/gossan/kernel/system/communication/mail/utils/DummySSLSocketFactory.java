package es.gossan.kernel.system.communication.mail.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.security.KeyStore;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;

import javax.net.SocketFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DummySSLSocketFactory extends SSLSocketFactory {

    private static final Logger logger = LoggerFactory.getLogger(DummySSLSocketFactory.class);

    private static final String CERTS_FILE = "certmail";
    private static final char[] CERTS_FILE_PASS = "0123456".toCharArray();
    // Esta factoría se encargará de coger los certificados que falten, ya que usa
    // un TrustManager que lo hace

    private SSLSocketFactory factory;

    public DummySSLSocketFactory() {
        try {
            File file = new File(CERTS_FILE);
            KeyStore ks = null;
            if (!file.exists()) {
                ks = KeyStore.getInstance(KeyStore.getDefaultType());
                ks.load(null, CERTS_FILE_PASS);
                // Store away the keystore.
                FileOutputStream fos = new FileOutputStream(CERTS_FILE);
                ks.store(fos, CERTS_FILE_PASS);
                fos.close();
            }
            logger.info("Loading KeyStore " + file.getAbsolutePath() + "...");

            InputStream in = new FileInputStream(file);

            ks = KeyStore.getInstance(KeyStore.getDefaultType());
            ks.load(in, CERTS_FILE_PASS);
            in.close();
            SSLContext context = SSLContext.getInstance("TLS");
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(ks);
            X509TrustManager defaultTrustManager = (X509TrustManager) tmf.getTrustManagers()[0];

            // Asignamos un nuevo TrustManager que se encargará de coger los
            // certificados nuevos
            SavingTrustManager tm = new SavingTrustManager(defaultTrustManager);
            context.init(null, new TrustManager[] { tm }, null);
            factory = (SSLSocketFactory) context.getSocketFactory();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // Este es el TrustManager que va a recoger y almacenar los certificasos nuevos
    // enviados por el server de correo (ver metodo checkServerTrusted)
    private static class SavingTrustManager implements X509TrustManager {
        private final X509TrustManager tm;

        SavingTrustManager(X509TrustManager tm) {
            this.tm = tm;
        }

        public X509Certificate[] getAcceptedIssuers() {
            return tm.getAcceptedIssuers();
        }

        public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            throw new UnsupportedOperationException();
        }

        public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {
            if (chain == null) {
                logger.info("Could not obtain server certificate chain");
                return;
            }

            try {
                File file = new File(CERTS_FILE);
                logger.info("Loading KeyStore " + file.getAbsolutePath() + "...");
                InputStream in = new FileInputStream(file);
                KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());
                ks.load(in, CERTS_FILE_PASS);
                in.close();

                for (int i = 0; i < chain.length; i++) {
                    X509Certificate cert = chain[i];
                    String alias = "el_host" + "-" + (i + 1);
                    ks.setCertificateEntry(alias, cert);
                    logger.debug("X509Certificate", cert);
                    logger.info("Added certificate to keystore '" + CERTS_FILE + "' using alias '" + alias + "'");
                }

                OutputStream out = new FileOutputStream(CERTS_FILE);
                ks.store(out, CERTS_FILE_PASS);
                out.close();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
            tm.checkServerTrusted(chain, authType);
        }
    }

    public static SocketFactory getDefault() {
        return new DummySSLSocketFactory();
    }

    public Socket createSocket(Socket socket, String s, int i, boolean flag) throws IOException {
        return factory.createSocket(socket, s, i, flag);
    }

    public Socket createSocket(InetAddress inaddr, int i, InetAddress inaddr1, int j) throws IOException {
        return factory.createSocket(inaddr, i, inaddr1, j);
    }

    public Socket createSocket(InetAddress inaddr, int i) throws IOException {
        return factory.createSocket(inaddr, i);
    }

    public Socket createSocket(String s, int i, InetAddress inaddr, int j) throws IOException {
        return factory.createSocket(s, i, inaddr, j);
    }

    public Socket createSocket(String s, int i) throws IOException {
        return factory.createSocket(s, i);
    }

    public String[] getDefaultCipherSuites() {
        return factory.getSupportedCipherSuites();
    }

    public String[] getSupportedCipherSuites() {
        return factory.getSupportedCipherSuites();
    }
}