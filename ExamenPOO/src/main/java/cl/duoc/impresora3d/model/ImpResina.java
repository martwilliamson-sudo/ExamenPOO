package cl.duoc.impresora3d.model;

public class ImpResina extends Impresora {

    public static final String TIPO = "Resina";

    private int longitudOndaImpresora;
    private boolean paraResinaDental;

    public ImpResina(String nombre, int costoInicial, int vidaUtil, int consumoElectrico, int longitudOndaImpresora, boolean paraResinaDental) {
        super(nombre,costoInicial,vidaUtil,consumoElectrico);
        setLongitudOndaImpresora(longitudOndaImpresora);
        setParaResinaDental(paraResinaDental);
    }

    public int getLongitudOndaImpresora(){
        return longitudOndaImpresora;
    }

    public void setLongitudOndaImpresora(int longitudOndaImpresora) {
        boolean longitudValidaImpresora = longitudOndaImpresora == 405
                || longitudOndaImpresora == 385
                || longitudOndaImpresora == 365;

        if (!longitudValidaImpresora) {
            throw new IllegalArgumentException("Debe elegir una longitud de onda válida");
        }
        this.longitudOndaImpresora = longitudOndaImpresora;
    }

    public boolean isParaResinaDental(){
        return paraResinaDental;
    }

    public void setParaResinaDental(boolean paraResinaDental){
        this.paraResinaDental = paraResinaDental;
    }


    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularCostoMaterial() {
        return 0;
    }

    @Override
    public double calcularCostoElectricidad() {
        return 0;
    }

    @Override
    public double calcularCostoMaquina() {
        return 0;
    }
}
