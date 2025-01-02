package es.gossan.kernel.app.co.cobros.redsys;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

import javax.crypto.BadPaddingException;
import javax.crypto.Cipher;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.Mac;
import javax.crypto.NoSuchPaddingException;
import javax.crypto.SecretKey;
import javax.crypto.spec.DESedeKeySpec;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;

import org.apache.commons.codec.binary.Base64;

public enum ApiMacSha256 {

    instance;

    /** Numero de bytes para obtener cadenas multiplos de 8 */
    private final short OCHO = 8;

    /**
     * 3DES Function
     * 
     * @throws InvalidKeyException
     * @throws NoSuchPaddingException
     * @throws NoSuchAlgorithmException
     * @throws InvalidAlgorithmParameterException
     * @throws UnsupportedEncodingException
     * @throws BadPaddingException
     * @throws IllegalBlockSizeException
     */
    private byte[] encrypt_3DES(final String claveHex, final String datos) throws InvalidKeyException, NoSuchAlgorithmException,
            NoSuchPaddingException, InvalidAlgorithmParameterException, UnsupportedEncodingException, IllegalBlockSizeException, BadPaddingException {
        byte[] ciphertext = null;
        // Crea la clave
        DESedeKeySpec desKeySpec = new DESedeKeySpec(toByteArray(claveHex));
        SecretKey desKey = new SecretKeySpec(desKeySpec.getKey(), "DESede");
        // Crea un cifrador
        Cipher desCipher = Cipher.getInstance("DESede/CBC/NoPadding");

        // Inicializa el cifrador para encriptar
        desCipher.init(Cipher.ENCRYPT_MODE, desKey, new IvParameterSpec(new byte[] { 0, 0, 0, 0, 0, 0, 0, 0 }));

        // Se añaden los 0 en bytes necesarios para que sea un múltiplo de 8
        int numeroCerosNecesarios = OCHO - (datos.length() % OCHO);
        if (numeroCerosNecesarios == OCHO) {
            numeroCerosNecesarios = 0;
        }
        ByteArrayOutputStream array = new ByteArrayOutputStream();
        array.write(datos.getBytes("UTF-8"), 0, datos.length());
        for (int i = 0; i < numeroCerosNecesarios; i++) {
            array.write(0);
        }
        byte[] cleartext = array.toByteArray();
        // Encripta el texto
        ciphertext = desCipher.doFinal(cleartext);
        return ciphertext;
    }

    /**
     * Base64 y HEX Functions
     * 
     * @throws UnsupportedEncodingException
     */
    private String encodeB64String(final byte[] data) throws UnsupportedEncodingException {
        return new String(Base64.encodeBase64(data), "UTF-8");
    }

    private byte[] decodeB64(final byte[] data) {
        return Base64.decodeBase64(data);
    }

    private String toHexadecimal(byte[] datos, int numBytes) {
        String resultado = "";
        ByteArrayInputStream input = new ByteArrayInputStream(datos, 0, numBytes);
        String cadAux;
        int leido = input.read();
        while (leido != -1) {
            cadAux = Integer.toHexString(leido);
            if (cadAux.length() < 2)// Hay que añadir un 0
                resultado += "0";
            resultado += cadAux;
            leido = input.read();
        }
        return resultado;
    }

    private byte[] toByteArray(String cadena) {
        // Si es impar se añade un 0 delante
        if (cadena.length() % 2 != 0)
            cadena = "0" + cadena;

        int longitud = cadena.length() / 2;
        int posicion = 0;
        String cadenaAux = null;
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        for (int i = 0; i < longitud; i++) {
            cadenaAux = cadena.substring(posicion, posicion + 2);
            posicion += 2;
            salida.write((char) Integer.parseInt(cadenaAux, 16));
        }
        return salida.toByteArray();
    }

    /**
     * MAC Function
     * 
     * @throws NoSuchAlgorithmException
     * @throws InvalidKeyException
     * @throws UnsupportedEncodingException
     * @throws IllegalStateException
     */
    private byte[] mac256(final String dsMerchantParameters, final byte[] secretKo)
            throws NoSuchAlgorithmException, InvalidKeyException, IllegalStateException, UnsupportedEncodingException {
        // Se hace el MAC con la clave de la operación "Ko" y se codifica en BASE64
        Mac sha256HMAC = Mac.getInstance("HmacSHA256");
        SecretKeySpec secretKey = new SecretKeySpec(secretKo, "HmacSHA256");
        sha256HMAC.init(secretKey);
        byte[] hash = sha256HMAC.doFinal(dsMerchantParameters.getBytes("UTF-8"));
        return hash;
    }

    public String createMerchantSignature(final String claveComercio, String order, String merchantParams)
            throws UnsupportedEncodingException, InvalidKeyException, NoSuchAlgorithmException, IllegalStateException, NoSuchPaddingException,
            InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
        byte[] clave = decodeB64(claveComercio.getBytes("UTF-8"));
        String secretKc = toHexadecimal(clave, clave.length);
        byte[] secretKo = encrypt_3DES(secretKc, order);

        // Se hace el MAC con la clave de la operación "Ko" y se codifica en BASE64
        byte[] hash = mac256(merchantParams, secretKo);
        String res = encodeB64String(hash);
        return res;
    }

    public String decodeMerchantParameters(final String datos) throws UnsupportedEncodingException {
        return new String(decodeB64UrlSafe(datos.getBytes("UTF-8")), "UTF-8");
    }

    public String createMerchantSignatureNotif(final String claveComercio, String order, final String merchantParams)
            throws UnsupportedEncodingException, InvalidKeyException, NoSuchAlgorithmException, IllegalStateException, NoSuchPaddingException,
            InvalidAlgorithmParameterException, IllegalBlockSizeException, BadPaddingException {
        byte[] clave = decodeB64(claveComercio.getBytes("UTF-8"));
        String secretKc = toHexadecimal(clave, clave.length);
        byte[] secretKo = encrypt_3DES(secretKc, order);

        // Se hace el MAC con la clave de la operacin "Ko" y se codifica en BASE64
        byte[] hash = mac256(merchantParams, secretKo);
        byte[] res = encodeB64UrlSafe(hash);
        return new String(res, "UTF-8");
    }

    private byte[] decodeB64UrlSafe(final byte[] data) {
        byte[] encode = Arrays.copyOf(data, data.length);
        for (int i = 0; i < encode.length; i++) {
            if (encode[i] == '-') {
                encode[i] = '+';
            } else if (encode[i] == '_') {
                encode[i] = '/';
            }
        }
        return Base64.decodeBase64(encode);
    }

    private byte[] encodeB64UrlSafe(final byte[] data) {
        byte[] encode = Base64.encodeBase64(data);
        for (int i = 0; i < encode.length; i++) {
            if (encode[i] == '+') {
                encode[i] = '-';
            } else if (encode[i] == '/') {
                encode[i] = '_';
            }
        }
        return encode;
    }

}