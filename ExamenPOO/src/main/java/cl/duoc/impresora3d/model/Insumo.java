package cl.duoc.impresora3d.model;

public abstract class Insumo {

    private int idInsumo;
    private String nombreInsumo;
    private int cantidadInsumo;
    private int precioInsumo;

    protected Insumo(int idInsumo, String nombreInsumo, int cantidadInsumo, int precioInsumo){
        setIdInsumo(idInsumo);
        setNombreInsumo(nombreInsumo);
        setCantidadInsumo(cantidadInsumo);
        setPrecioInsumo(precioInsumo);
    }

    public int getIdInsumo(){
        return idInsumo;
    }

    public void setIdInsumo(int idInsumo){
        if (idInsumo < 0){
            throw new IllegalArgumentException("El id debe ser mayor a 0");
        }
        this.idInsumo = idInsumo;
    }

    public String getNombreInsumo(){
        return nombreInsumo;
    }

    public void setNombreInsumo(String nombreInsumo){
        if (nombreInsumo== null || nombreInsumo.isBlank()){
            throw new IllegalArgumentException("El nombre no puede estar en blanco");
        }
        this.nombreInsumo = nombreInsumo;
    }

    public int getCantidadInsumo(){
        return cantidadInsumo;
    }

    public void setCantidadInsumo(int cantidadInsumo){
        if (cantidadInsumo < 0){
            throw new IllegalArgumentException("La cantidad debe ser 1 o mas");
        }
        this.cantidadInsumo = cantidadInsumo;
    }

    public int getPrecioInsumo(){
        return precioInsumo;
    }

    public void setPrecioInsumo(int precioInsumo){
        if (precioInsumo < 0){
            throw new IllegalArgumentException("El precio debe ser mayor a 0");
        }
        this.precioInsumo = precioInsumo;
    }

    public abstract String getTipo();

    public double calcularPrecioPorGramo(){
        if (cantidadInsumo <= 0) throw new IllegalArgumentException("La cantidad del insumo debe ser mayor a cero");
        return (double) precioInsumo / cantidadInsumo;
    }
    public double calcularCostoMaterial(double gramos){
        if (!Double.isFinite(gramos) || gramos <= 0) throw new IllegalArgumentException("Ingrese una cantidad positiva de gramos");
        return calcularPrecioPorGramo() * gramos;
    }

}
