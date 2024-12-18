package es.gossan.kernel.app.it.avatel.atenea;

public interface IRollbackIndexChangeSubscriberAtenea {

    public void rollbackIndexlucene(long origenCliente, long destinoCliente);
}
