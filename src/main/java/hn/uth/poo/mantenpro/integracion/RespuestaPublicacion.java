package hn.uth.poo.mantenpro.integracion;

/** Resultado de un POST/PUT/DELETE: método, código HTTP, id devuelto y cuerpo de la respuesta. */
public class RespuestaPublicacion {

    private final String metodo;
    private final int codigoHttp;
    private final Integer idRemoto;
    private final String cuerpo;

    public RespuestaPublicacion(String metodo, int codigoHttp, Integer idRemoto, String cuerpo) {
        this.metodo = metodo;
        this.codigoHttp = codigoHttp;
        this.idRemoto = idRemoto;
        this.cuerpo = cuerpo;
    }

    public String getMetodo() {
        return metodo;
    }

    public int getCodigoHttp() {
        return codigoHttp;
    }

    public Integer getIdRemoto() {
        return idRemoto;
    }

    public String getCuerpo() {
        return cuerpo;
    }
}
