import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;

public class Dashboard extends JFrame {
    final Color ink=new Color(25,43,63), muted=new Color(91,109,128);
    final JLabel clock=new JLabel("00 / 90 sn"), info=new JLabel("Başlatmaya hazır");
    final JComboBox<String> scenario=new JComboBox<>(new String[]{"Normal veri seti","Zorlayıcı: S0=10, S2=11, S8=12"});
    final JButton start=new JButton("Simülasyonu başlat"), graph=new JButton("Grafiği göster");
    final ChickenCard[] cards=new ChickenCard[10];
    FeederMonitor monitor; SwingWorker<Void,FeederMonitor.View[]> worker;
    Dashboard(boolean hard){
        super("Tavuk Çiftliği | Kesintili EDF");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1100,790);setMinimumSize(new Dimension(780,680));setLocationRelativeTo(null);
        JPanel root=new JPanel(new BorderLayout(12,12));root.setBackground(new Color(238,243,248));root.setBorder(new EmptyBorder(16,20,16,20));setContentPane(root);
        JPanel top=new JPanel(new BorderLayout(8,8));top.setOpaque(false);JLabel title=new JLabel("Tavuk Çiftliği — EDF Monitörü");title.setFont(new Font("SansSerif",Font.BOLD,24));title.setForeground(ink);top.add(title,BorderLayout.WEST);clock.setFont(new Font("SansSerif",Font.BOLD,24));top.add(clock,BorderLayout.EAST);
        JPanel controls=new JPanel(new FlowLayout(FlowLayout.LEFT));controls.setOpaque(false);controls.add(scenario);controls.add(start);controls.add(graph);controls.add(info);top.add(controls,BorderLayout.SOUTH);root.add(top,BorderLayout.NORTH);
        JPanel grid=new JPanel(new GridLayout(5,2,10,8));grid.setOpaque(false);for(int i=0;i<10;i++){cards[i]=new ChickenCard(i);grid.add(cards[i]);}root.add(grid,BorderLayout.CENTER);
        JLabel legend=new JLabel("TOK: mavi   |   YİYOR: yeşil   |   ACIKTI: turuncu   |   ÖLÜ: kırmızı   •   Yemlik kapasitesi: 3");legend.setForeground(muted);root.add(legend,BorderLayout.SOUTH);
        graph.setEnabled(false);scenario.setSelectedIndex(hard?1:0);preview();scenario.addActionListener(e->preview());start.addActionListener(e->launch());graph.addActionListener(e->showGraph());
    }
    void preview(){if(start.isEnabled()){FeederMonitor m=new FeederMonitor(scenario.getSelectedIndex()==1);refresh(m.snapshot(),0);}}
    void launch(){monitor=new FeederMonitor(scenario.getSelectedIndex()==1);start.setEnabled(false);scenario.setEnabled(false);graph.setEnabled(false);refresh(monitor.snapshot(),0);monitor.start();
        worker=new SwingWorker<>(){
            protected Void doInBackground() throws Exception {long begin=System.nanoTime();try{for(int i=1;i<=90;i++){long wait=begin+i*1_000_000_000L-System.nanoTime();if(wait>0)java.util.concurrent.TimeUnit.NANOSECONDS.sleep(wait);monitor.step();publish(monitor.snapshot());}}finally{monitor.finish();for(Chicken c:monitor.chickens)c.join();}return null;}
            protected void process(java.util.List<FeederMonitor.View[]> chunks){refresh(chunks.get(chunks.size()-1),monitor.time());}
            protected void done(){try{get();refresh(monitor.snapshot(),90);System.out.println(monitor.summary());graph.setEnabled(true);showGraph();}catch(Exception ex){JOptionPane.showMessageDialog(Dashboard.this,ex.toString());}finally{start.setEnabled(true);scenario.setEnabled(true);}}
        };worker.execute();
    }
    void refresh(FeederMonitor.View[] views,int t){int eating=0,dead=0;for(var v:views){cards[v.id()].update(v);if(v.state()==Chicken.State.EATING)eating++;if(v.state()==Chicken.State.DEAD)dead++;}clock.setText(String.format("%02d / 90 sn",t));info.setText("Yemlik: "+eating+"/3  |  Hayatta: "+(10-dead)+"  |  Ölü: "+dead);}
    void showGraph(){JFrame f=new JFrame("90 saniyelik doygunluk grafiği");f.setDefaultCloseOperation(DISPOSE_ON_CLOSE);f.add(new GraphPanel(monitor));f.setSize(1200,650);f.setLocationRelativeTo(this);f.setVisible(true);}
    class ChickenCard extends JPanel {
        JLabel heading=new JLabel(); JProgressBar food=new JProgressBar(), full=new JProgressBar(), hunger=new JProgressBar();
        ChickenCard(int id){setLayout(new GridLayout(4,1,2,2));setBorder(new CompoundBorder(new LineBorder(new Color(190,204,217),1,true),new EmptyBorder(5,12,5,12)));heading.setFont(new Font("SansSerif",Font.BOLD,15));add(heading);add(line("Yeme (C)",food,new Color(36,145,93)));add(line("Tokluk (T)",full,new Color(49,113,193)));add(line("Deadline (S)",hunger,new Color(195,65,65)));}
        JPanel line(String name,JProgressBar bar,Color color){JPanel p=new JPanel(new BorderLayout(8,0));p.setOpaque(false);JLabel label=new JLabel(name);label.setPreferredSize(new Dimension(95,16));p.add(label,BorderLayout.WEST);bar.setStringPainted(true);bar.setForeground(color);p.add(bar);return p;}
        void bar(JProgressBar b,int value,int max){b.setMaximum(max);b.setValue(value);b.setString(value+" / "+max+" sn");}
        void update(FeederMonitor.View v){String state;Color bg;switch(v.state()){case EATING:state="YİYOR";bg=new Color(211,244,219);break;case HUNGRY:state="ACIKTI";bg=new Color(255,232,193);break;case DEAD:state="ÖLÜ";bg=new Color(255,210,210);break;default:state="TOK";bg=new Color(221,235,251);}setBackground(bg);heading.setText("Tavuk "+v.id()+"  •  "+state);bar(food,v.state()==Chicken.State.DEAD?0:v.food(),v.C());bar(full,v.full(),v.T());bar(hunger,v.remaining(),v.S());}
    }
}
