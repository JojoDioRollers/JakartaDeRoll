public class Roll_Skill implements Roll {
    private int bonus;
    public int roll(){
        return (new Roll_OE().roll())+bonus;
    }
    public Roll_Init(CharacterGame character, String skill){
        this.bonus = character.sheet.getBonus(skill);
    }
}
