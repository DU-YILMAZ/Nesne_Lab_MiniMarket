package market;

// Sepetteki urun ve adedi
public class SepetUrunu {

    private Urun urun;
    private int adet;

    public SepetUrunu(Urun urun, int adet) {
        this.urun = urun;
        this.adet = adet;
    }

    public Urun getUrun() { return urun; }
    public int getAdet() { return adet; }
    public void setAdet(int adet) { this.adet = adet; }
    public String getAd() { return urun.getAd(); }
    public double getToplam() { return urun.getFiyat() * adet; }
}
