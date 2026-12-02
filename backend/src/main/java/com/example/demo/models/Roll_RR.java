public class Roll_RR implements Roll {
    private int bonus;
    public int roll(){
        return (new Roll_OE().roll())+bonus;
    }
    public Roll_Init(CharacterGame character, Res res){
        this.bonus = character.sheet.getRes(res);
    }
}
