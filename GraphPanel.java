import javax.swing.*;
import java.awt.*;
public class GraphPanel extends JPanel {
    final FeederMonitor m;
    final Color[] colors={new Color(190,42,55),new Color(39,89,195),new Color(37,133,67),new Color(132,63,180),new Color(185,130,0),new Color(0,143,159),new Color(216,82,140),new Color(45,51,62),new Color(130,86,48),new Color(102,113,150)};
    GraphPanel(FeederMonitor m){this.m=m;setBackground(Color.WHITE);}
    protected void paintComponent(Graphics graphics){super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);int l=85,r=getWidth()-165,t=95,b=getHeight()-80; if(r<=l||b<=t){g.dispose();return;}
        g.setColor(new Color(25,43,63));g.setFont(new Font("SansSerif",Font.BOLD,24));g.drawString("90 saniyelik doygunluk grafiği",l,35);g.setFont(new Font("SansSerif",Font.PLAIN,14));g.drawString(m.hard?"Zorlayıcı veri seti • S0=10, S2=11, S8=12":"Normal veri seti • 10 tavuk / 3 yemlik yeri",l,60);
        for(int v=-100;v<=100;v+=25){int y=b-(v+100)*(b-t)/200;g.setColor(v==0?new Color(150,160,170):new Color(225,231,237));g.drawLine(l,y,r,y);g.setColor(Color.DARK_GRAY);g.drawString(v+"%",l-55,y+5);}
        for(int s=0;s<=90;s+=10){int x=l+s*(r-l)/90;g.setColor(new Color(230,235,240));g.drawLine(x,t,x,b);g.setColor(Color.DARK_GRAY);g.drawString(""+s,x-7,b+20);}
        g.setColor(Color.DARK_GRAY);g.drawRect(l,t,r-l,b-t);g.drawString("Zaman (saniye)",(l+r)/2-45,b+46);g.drawString("Doygunluk (%)",l,t-12);
        for(int i=0;i<10;i++){g.setColor(colors[i]);g.setStroke(new BasicStroke(2f));for(int s=1;s<=90;s++){int x1=l+(s-1)*(r-l)/90,x2=l+s*(r-l)/90;int y1=b-(int)Math.round((m.history[i][s-1]+100)*(b-t)/200),y2=b-(int)Math.round((m.history[i][s]+100)*(b-t)/200);g.drawLine(x1,y1,x2,y2);}int y=t+20+i*30;g.drawLine(r+15,y,r+42,y);g.drawString("Tavuk "+i,r+48,y+5);}
        g.dispose();}
}
