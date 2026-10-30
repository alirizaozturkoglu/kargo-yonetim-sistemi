package kargo;
public enum KargoDurumu{
    OLUSTURULDU("Kargonuz Oluşturuldu"),
    TRANSFERDE("Kargonuz Transferde"),
    DAGITIMDA("Kargonuz Dağıtımda"),
    TESLİM_EDİLDİ("Kargonuz teslim edildi");
    
    private final String etiket;
    KargoDurumu(String etiket){
    this.etiket=etiket;
}
     @Override
    public String toString() {
        return etiket;
    }
}
