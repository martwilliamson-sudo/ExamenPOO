package cl.duoc.Impresora3D.model;

public class Impresora {

    private int codigo;
    private String nombre;
    private int costoInicial;
    private int vidaUtil;
    private String Uso;

    public Impresora(int codigo, String nombre, int costoInicial, int vidaUtil, String uso) {
        this.codigo = codigo;
        this.nombre = nombre;
        this.costoInicial = costoInicial;
        this.vidaUtil = vidaUtil;
        Uso = uso;
    }

    //Debemos crear las verificaciones en getter and setter
    //Agregar protected y obtener costos

    public Impresora(int codigo) {
        this.codigo = codigo;
    }

    public int getCodigo() {
        return codigo;
    }

    public void setCodigo(int codigo) {
        this.codigo = codigo;
    }

    public int getCostoInicial() {
        return costoInicial;
    }

    public void setCostoInicial(int costoInicial) {
        this.costoInicial = costoInicial;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getVidaUtil() {
        return vidaUtil;
    }

    public void setVidaUtil(int vidaUtil) {
        this.vidaUtil = vidaUtil;
    }

    public String getUso() {
        return Uso;
    }

    public void setUso(String uso) {
        Uso = uso;
    }

    @Override
    public String toString() {
        return "Impresora{" +
                "codigo=" + codigo +
                ", nombre='" + nombre + '\'' +
                ", costoInicial=" + costoInicial +
                ", vidaUtil=" + vidaUtil +
                ", Uso='" + Uso + '\'' +
                '}';
    }
}
