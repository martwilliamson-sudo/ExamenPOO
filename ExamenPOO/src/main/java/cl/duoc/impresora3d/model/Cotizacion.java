package cl.duoc.impresora3d.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Cotizacion {
    private int idCotizacion;
    private final int idImpresora, idInsumo;
    private final String nombreImpresora, nombreInsumo;
    private final double horasImpresion, cantidadMaterial, costoMaterial, costoMaquina;

    public Cotizacion(Impresora impresora, Insumo insumo, double horas, double gramos){
        this(0, impresora.getId(), insumo.getIdInsumo(), impresora.getNombre(), insumo.getNombreInsumo(),
                horas, gramos, redondear(insumo.calcularCostoMaterial(gramos)), redondear(impresora.calcularCostoMaquina(horas)));
        if (!(impresora instanceof ImpFilamento && insumo instanceof Filamento)
                && !(impresora instanceof ImpResina && insumo instanceof Resina))
            throw new IllegalArgumentException("Material incompatible con la impresora");
    }
    public Cotizacion(int id, int idImpresora, int idInsumo, String nombreImpresora, String nombreInsumo,
                      double horas, double gramos, double costoMaterial, double costoMaquina){
        this.idCotizacion = id;
        this.idImpresora = idImpresora;
        this.idInsumo = idInsumo;
        this.nombreImpresora = nombreImpresora;
        this.nombreInsumo = nombreInsumo;
        this.horasImpresion = horas;
        this.cantidadMaterial = gramos;
        this.costoMaterial = costoMaterial;
        this.costoMaquina = costoMaquina;
    }
    private static double redondear(double valor){
        if (!Double.isFinite(valor)) throw new IllegalArgumentException("Costo fuera de rango");
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
    public int getIdCotizacion(){ return idCotizacion; }
    public void setIdCotizacion(int id){ this.idCotizacion = id; }
    public int getIdImpresora(){ return idImpresora; }
    public int getIdInsumo(){ return idInsumo; }
    public String getNombreImpresora(){ return nombreImpresora; }
    public String getNombreInsumo(){ return nombreInsumo; }
    public double getHorasImpresion(){ return horasImpresion; }
    public double getCantidadMaterial(){ return cantidadMaterial; }
    public double getCostoMaterial(){ return costoMaterial; }
    public double getCostoMaquina(){ return costoMaquina; }
    public double getTotal(){ return redondear(costoMaterial + costoMaquina); }
}
