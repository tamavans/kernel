package es.gossan.kernel.app.bi.process.dto;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class DatoSocket {

    /** Primer atributo, un int */
    private int c = 0;

    /** Segundo atributo, un String */
    private String d = "";

    /**
     * Constructor. Guarda la cadena en el atributo d y calcula su longitud para guardarla en el atricuto c.
     */
    public DatoSocket(String cadena) {
        // Si la cadena no es null, se guarda la cadena y su longitud
        if (cadena != null) {
            c = cadena.length();
            d = cadena;
        }
    }

    /**
     * Método para devolver un String en el que se represente el valor de todos los atributos.
     */
    public String toString() {
        String resultado;
        resultado = Integer.toString(c) + " -- " + d;
        return resultado;
    }

    /**
     * Método para escribir los atributos de esta clase en un DataOutputStream de forma que luego pueda entenderlos un programa en C.
     */
    public void writeObject(DataOutputStream out) throws IOException {
        // Convertir la cadena a UTF-8 explícitamente
        byte[] utf8Bytes = d.getBytes(StandardCharsets.UTF_8);

        // Se envía la longitud de la cadena + 1 por el \0 necesario en C
        out.writeInt(utf8Bytes.length + 1);

        // Enviar la cadena como bytes UTF-8
        out.write(utf8Bytes);

        // Enviar el carácter nulo final (\0)
        out.writeByte('\0');
    }

    /**
     * Método que lee los atributos de esta clase de un DataInputStream tal cual nos los envía un programa en C. Este método no contempla el caso de
     * que se envíe una cadena "", es decir, un único \0.
     */
    public void readObject(DataInputStream in) throws IOException {
        // Se lee la longitud de la cadena y se le resta 1 para eliminar el \0 que nos envía C
        c = in.readInt() - 1;

        // Leer los bytes de la cadena
        byte[] aux = new byte[c];
        in.readFully(aux); // Asegura que se lean exactamente c bytes

        // Convertir los bytes a String usando UTF-8
        d = new String(aux, StandardCharsets.UTF_8);

        // Leer el byte \0 de terminación (no se usa, solo se descarta)
        in.readByte();
    }

    /**
     * @return the c
     */
    public int getC() {
        return c;
    }

    /**
     * @return the d
     */
    public String getD() {
        return d;
    }
}
