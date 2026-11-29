public class Roll_Endu implements Roll {
    private int bonus;
    private CharacterGame character;
    public int roll(){
        return (new Roll_Skill(character,"Body_Development").roll())+bonus;
    }
    public Roll_Init(CharacterGame character, Res res){
        this.bonus = character.sheet.getEndurance();
        this.character = character;
    }
}
