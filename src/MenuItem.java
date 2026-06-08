public class MenuItem {

    private String id;
    private String name;
    private int price;
    private int cookTime;

    public MenuItem (String id, String name, int price, int cookTime){
        this.id = id;
        this.name = name;
        this.price = price;
        this.cookTime = cookTime;
    }

    public String getId(){
        return id;
    }

    public String getName(){
        return name;
    }

    public int getPrice(){
        return price;
    }

    public int getCookTime(){
        return cookTime;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setPrice(int price){
        this.price = price;
    }
}
