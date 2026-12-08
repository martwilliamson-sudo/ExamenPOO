package cl.duoc.impresora3d.model;

public class ImpResina extends Impresora {

    public static final String TIPO = "Resina";

    private int longitudOnda;
    private boolean paraResinaDental;

    public ImpResina(String nombre, int costoInicial, int vidaUtil, int consumoElectrico, int longitudOnda, boolean paraResinaDental) {
        super(nombre,costoInicial,vidaUtil,consumoElectrico);
        setLongitudOnda(longitudOnda);
        setParaResinaDental(paraResinaDental);
    }

    public int getLongitudOnda (){
        return longitudOnda;
    }

    public void setLongitudOnda(int longitudOnda) {
        boolean longitudValida = longitudOnda == 405
                || longitudOnda == 385
                || longitudOnda == 365;

        if (!longitudValida) {
            throw new IllegalArgumentException("Debe elegir una longitud de onda válida");
        }
        this.longitudOnda = longitudOnda;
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
