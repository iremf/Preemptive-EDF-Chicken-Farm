import javax.swing.*;
import java.util.concurrent.*;
import java.io.File;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

public class SimulationMain {
    public static void main(String[] args) throws Exception {
        boolean hard=java.util.Arrays.asList(args).contains("--hard");
        boolean fast=java.util.Arrays.asList(args).contains("--fast");
        if(fast){runTest(hard);return;}
        SwingUtilities.invokeLater(()->new Dashboard(hard).setVisible(true));
    }
    static void runTest(boolean hard) throws Exception {
        FeederMonitor m=new FeederMonitor(hard);m.start();
        try{for(int i=0;i<90;i++)m.step();}finally{m.finish();for(Chicken c:m.chickens)c.join();}
        System.out.println(m.summary());
        GraphPanel p=new GraphPanel(m);p.setSize(1200,650);
        BufferedImage img=new BufferedImage(1200,650,BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g=img.createGraphics();p.paint(g);g.dispose();
        ImageIO.write(img,"png",new File(hard?"grafik_zor.png":"grafik_normal.png"));
    }
}
