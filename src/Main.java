public class Main {
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver MySQL TERDETEKSI");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
