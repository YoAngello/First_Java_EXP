package Classes;

import annotation.Repeat;

public class MyClass {
    public void Nothing(){
        System.out.println("Stroca");
    }
    @Repeat(times = 2)
    public void AbsoluteNothing(){
        System.out.println("Absolute Stroca");
    }
    //@Repeat(times = 9)
    protected void NothingToNothing(){
        System.out.println("bibki");
    }
    @Repeat(times = 101010101)
    protected void BrrBrrBrr(){
        System.out.println("paravozic");
    }
    //@Repeat(times =1)
    private void VivodBukv(String Bukvi){
        System.out.println(Bukvi);
    }
    @Repeat(times =3)
    private void VivodCifraMinusOdin(int c){
        System.out.println(c-2);
    }

}
