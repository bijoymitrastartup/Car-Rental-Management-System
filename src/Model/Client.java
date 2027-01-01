package Model;

public class Client extends User{
    public Client(){
        super();
    }

    @Override
    public void showList() {
        System.out.println("\n1.View All Cars");
        System.out.println("2.Rent Cars");
        System.out.println("3.Return Cars");
        System.out.println("4.Show My Rents");
        System.out.println("5.Show My Cars");
        System.out.println("6.Edit My Data");
        System.out.println("7.Exit");
    }
}
