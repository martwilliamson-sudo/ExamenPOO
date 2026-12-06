package cl.duoc.impresora3d.model;

public abstract class Impresora {

    private String codigo;
    private String nombre;
    private int costoInicial;
    private int vidaUtil;
    private int consumoElectrico;


    protected Impresora(String nombre, int costoInicial, int vidaUtil, int consumoElectrico){
        setNombre(nombre);
        setCostoInicial(costoInicial);
        setVidaUtil(vidaUtil);
        setConsumoElectrico(consumoElectrico);
    }
    //CODIGO
    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo){
        if (codigo==null || codigo.isBlank()){
            throw new IllegalArgumentException("El codigo no puede estar en blanco");
        }
        this.codigo = codigo.trim();
    }
    //NOMBRE
    public String getNombre(){
        return nombre;
    }

    public void setNombre(String nombre){
        if (nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre no puede estar vacio");
        }
        this.nombre = nombre.trim();
    }
    //COSTO INICIAL
    public int getCostoInicial(){
        return costoInicial;
    }

    public void setCostoInicial(int costoInicial){
        if (costoInicial < 0){
            throw new IllegalArgumentException("El costo inicial debe ser mayor a 0");
        }
        this.costoInicial = costoInicial;
    }
    //VIDA UTIL
    public int getVidaUtil(){
        return vidaUtil;
    }

    public void setVidaUtil(int vidaUtil){
        if (vidaUtil < 0){
            throw new IllegalArgumentException("La vida util debe ser mayor a 0");
        }
        this.vidaUtil = vidaUtil;
    }
    //CONSUMO ELECTRICO
    public int getConsumoElectrico(){
        return consumoElectrico;
    }

    public void setConsumoElectrico(int consumoElectrico){
        if (consumoElectrico < 0 ){
            throw new IllegalArgumentException("El consumo electrico debe ser mayor a 0");
        }
        this.consumoElectrico = consumoElectrico;
    }

    public abstract String getTipo();

    public abstract double calcularCostoMaterial();

    public abstract double calcularCostoElectricidad();

    public abstract double calcularCostoMaquina();




}
