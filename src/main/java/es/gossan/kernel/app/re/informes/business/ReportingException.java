package es.gossan.kernel.app.re.informes.business;

public class ReportingException extends Exception {

    private static final long serialVersionUID = 8017477269013843547L;

    public ReportingException(String message, Throwable th) {
        super(message, th);
    }

}
