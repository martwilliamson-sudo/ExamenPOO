package cl.duoc.impresora3d.model;

public class Filamento extends Insumo{


    public static final String TIPOINSUMO = "Filamento";

    private int rangoBajoTemperatura;
    private int rangoAltoTemperatura;
    private String usoFilamento;


    public Filamento(int idInsumo, String nombreInsumo, int cantidadInsumo, int precioInsumo, int rangoBajoTemperatura, int rangoAltoTemperatura, String usoFilamento) {
        super(idInsumo, nombreInsumo, cantidadInsumo, precioInsumo);
        setRangoBajoTemperatura(rangoBajoTemperatura);
        setRangoAltoTemperatura(rangoAltoTemperatura);
        setUsoFilamento(usoFilamento);
    }

    public int getRangoBajoTemperatura(){
        return rangoBajoTemperatura;
    }

    public void setRangoBajoTemperatura(int rangoBajoTemperatura){
        if (rangoBajoTemperatura < 170 || rangoBajoTemperatura > 450){
            throw new IllegalArgumentException("La temperatura minima de impresion debe estar entre 170 y 445 °C");
        }
        this.rangoBajoTemperatura = rangoBajoTemperatura;
    }

    public int getRangoAltoTemperatura(){
        return rangoAltoTemperatura;
    }

    public void setRangoAltoTemperatura(int rangoAltoTemperatura){
        if (rangoAltoTemperatura <= getRangoBajoTemperatura()){
            throw new IllegalArgumentException("La temperatura de impresion maxima debe ser mayor a la minima");
        } else if (rangoAltoTemperatura < 170 || rangoAltoTemperatura > 450){
            throw new IllegalArgumentException("La temperatura maxima de impresion debe estar entre 170 y 450°C ");
        }
        this.rangoAltoTemperatura = rangoAltoTemperatura;
    }

    public String getUsoFilamento(){
        return usoFilamento;
    }

    public void setUsoFilamento(String usoFilamento) {
        if (usoFilamento == null||usoFilamento.isBlank()){
            throw new IllegalArgumentException("El tipo de uso no puede estar en blanco");
        }
        this.usoFilamento = usoFilamento.trim();

    }

    @Override
    public String getTipo() {
        return TIPOINSUMO;
    }






}
