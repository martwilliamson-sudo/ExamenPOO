package cl.duoc.impresora3d.model;

public class ImpFilamento extends Impresora {

    public static final String TIPO = "Filamento";

    private int velocidadMaxima;
    private int temperaturaMaxima;
    private boolean camaraCerrada;

    public ImpFilamento(String nombre, int costoInicial, int vidaUtil, int consumoElectrico, int velocidadMaxima, int temperaturaMaxima, boolean camaraCerrada) {
        super(nombre,costoInicial,vidaUtil,consumoElectrico);
        setVelocidadMaxima(velocidadMaxima);
        setTemperaturaMaxima(temperaturaMaxima);
        this.camaraCerrada = camaraCerrada;
    }

    public int getVelocidadMaxima(){
        return velocidadMaxima;
    }

    public void setVelocidadMaxima(int velocidadMaxima){
        if (velocidadMaxima < 0){
            throw new IllegalArgumentException("La velocidad maxima debe ser un numero positivo");
        }
        this.velocidadMaxima = velocidadMaxima;
    }

    public int getTemperaturaMaxima(){
        return temperaturaMaxima;
    }

    public void setTemperaturaMaxima(int temperaturaMaxima){
        if (temperaturaMaxima <0){
            throw new IllegalArgumentException("La temperatura debe ser mayor a 0");
        }
        this.temperaturaMaxima = temperaturaMaxima;
    }

    public boolean isCamaraCerrada(){
        return camaraCerrada;
    }

    public void setCamaraCerrada(boolean camaraCerrada){
        this.camaraCerrada = camaraCerrada;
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
