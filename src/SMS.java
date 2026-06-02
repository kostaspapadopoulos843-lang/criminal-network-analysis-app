public class SMS extends Communication{
    private String Message;


    public SMS(String num1, String num2, int day, int month, int year, String message) {
        super(num1, num2, day, month, year);
        Message = message;
    }

    public String getMessage() {
        return Message;
    }

    public void printInfo() {
        System.out.println("This SMS has the following info");
        super.printInfo();
        System.out.println("Text: "+ Message);
    }




}