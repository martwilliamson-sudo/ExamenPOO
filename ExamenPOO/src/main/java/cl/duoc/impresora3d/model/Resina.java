package cl.duoc.impresora3d.model;

public class Resina extends Insumo{


    public static final String TIPOINSUMO = "Resina";

    private int longitudOndaResina;
    private boolean usoDental;

    public Resina(int idInsumo, String nombreInsumo, int cantidadInsumo, int precioInsumo, int longitudOndaResina, boolean usoDental) {
        super(idInsumo, nombreInsumo, cantidadInsumo, precioInsumo);
        setLongitudOndaResina(longitudOndaResina);
        setUsoDental(usoDental);
    }

    public int getLongitudOndaResina(){
        return longitudOndaResina;
    }

    public void setLongitudOndaResina(int longitudOndaResina){
        boolean longitudValidaResina = longitudOndaResina == 405
                || longitudOndaResina == 385
                || longitudOndaResina == 365;

        if (!longitudValidaResina) {
            throw new IllegalArgumentException("Debe elegir una longitud de onda válida");
        }
        this.longitudOndaResina = longitudOndaResina;
    }

    public boolean isResinaDental(){
        return usoDental;
    }

    public void setUsoDental(boolean usoDental){
        this.usoDental = usoDental;
    }



    @Override
    public String getTipo() {
        return TIPOINSUMO;
    }
}
