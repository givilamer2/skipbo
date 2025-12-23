public class test {
    public static void main(String[] args) {
        System.out.println("this is main thread");
        new Thread (new test2()).start();
    }
}
