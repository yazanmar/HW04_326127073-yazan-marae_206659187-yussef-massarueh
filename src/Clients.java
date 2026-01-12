
public class Clients {
   private String businessname;
   private int businessnumber;
   private String itemname;
   
   public Clients(String businessname,int businessnumber,String itemname) {
	    this.businessname=businessname;
	    this.businessnumber=businessnumber;
	    this.itemname=itemname;
   }
   public String businessname() {
       return businessname;
   }

   public int businessnumber() {
       return businessnumber;
   }
   public String itemname() {
       return itemname;
   }
}
