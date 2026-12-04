import java.util.*;
import java.util.concurrent.locks.*;

public class FeederMonitor {
    static final int DURATION=90, CAPACITY=3;
    final ReentrantLock lock=new ReentrantLock();
    final Condition tickReady=lock.newCondition(), allDone=lock.newCondition();
    final Chicken[] chickens=new Chicken[10];
    final double[][] history=new double[10][DURATION+1];
    private int tick=0, completed=0;
    private boolean stopped=false;
    int preemptions=0, maxEating=0;
    final boolean hard;
    FeederMonitor(boolean hard) {
        this.hard=hard;
        int[][] data={{15,20,25},{4,15,6},{12,25,22},{5,12,7},{15,30,28},{6,18,8},{10,22,15},{3,10,4},{14,28,24},{7,19,10}};
        if(hard){data[0][2]=10;data[2][2]=11;data[8][2]=12;}
        for(int i=0;i<10;i++) chickens[i]=new Chicken(i,data[i][0],data[i][1],data[i][2],this);
        record();
    }
    void start(){ for(Chicken c:chickens)c.start(); }
    void worker(Chicken c){
        lock.lock();
        try { int seen=0; while(!stopped){
            while(!stopped && tick==seen) tickReady.await();
            if(stopped) break;
            seen=tick; c.update(tick); completed++; if(completed==chickens.length) allDone.signal();
        }} catch(InterruptedException e){Thread.currentThread().interrupt(); stopped=true; allDone.signalAll();tickReady.signalAll();}
        finally{lock.unlock();}
    }
    void step() throws InterruptedException {
        lock.lock();
        try { if(stopped || tick>=DURATION)return; completed=0;tick++;tickReady.signalAll();
            while(completed<chickens.length && !stopped)allDone.await();
            if(stopped)throw new InterruptedException("Simulasyon durdu");
            schedule();record();
        } finally{lock.unlock();}
    }
    // EDF: en erken mutlak deadline'a sahip bekleyen tavuk seçilir.
    private void schedule(){
        Comparator<Chicken> order=Comparator.comparingInt((Chicken c)->c.deadline).thenComparingInt(c->c.id);
        PriorityQueue<Chicken> waiting=new PriorityQueue<>(order);
        ArrayList<Chicken> eating=new ArrayList<>();
        for(Chicken c:chickens){if(c.state==Chicken.State.HUNGRY)waiting.add(c);else if(c.state==Chicken.State.EATING)eating.add(c);}
        while(!waiting.isEmpty()){
            Chicken next=waiting.peek();
            if(eating.size()==CAPACITY){
                Chicken worst=Collections.max(eating,order);
                if(next.deadline>=worst.deadline)break;
                eating.remove(worst);worst.preempt(tick);preemptions++;
                if(worst.state==Chicken.State.HUNGRY)waiting.add(worst);
            }
            waiting.remove(next);next.state=Chicken.State.EATING;eating.add(next);log(tick,next.id,"YEMLIKTE; deadline="+next.deadline);
        }
        maxEating=Math.max(maxEating,eating.size());
        if(eating.size()>CAPACITY)throw new IllegalStateException("Kapasite asildi");
    }
    private void record(){for(Chicken c:chickens){double value;
        switch(c.state){case DEAD:value=-100;break;case FULL:value=100.0*c.full/c.T;break;
        case HUNGRY:case EATING:
            // Açlık başlangıcından deadline'a doğru azalan, yem ilerlemesiyle artan gösterge.
            value=c.food>0?100.0*c.food/c.C:-100.0*Math.max(0,tick-c.hungerStart)/c.S;break;
        default:throw new IllegalStateException();}
        history[c.id][tick]=Math.max(-100,Math.min(100,value));}}
    record View(int id,int C,int T,int S,Chicken.State state,int food,int full,int remaining){}
    View[] snapshot(){lock.lock();try{View[] a=new View[10];for(Chicken c:chickens)a[c.id]=new View(c.id,c.C,c.T,c.S,c.state,c.food,c.full,c.state==Chicken.State.DEAD?0:c.state==Chicken.State.FULL?c.S:Math.max(0,c.deadline-tick));return a;}finally{lock.unlock();}}
    int time(){lock.lock();try{return tick;}finally{lock.unlock();}}
    void finish(){lock.lock();try{stopped=true;tickReady.signalAll();allDone.signalAll();}finally{lock.unlock();}}
    void log(int time,int id,String message){System.out.printf("[%02d sn] Tavuk %d: %s%n",time,id,message);}
    String summary(){StringBuilder b=new StringBuilder("Senaryo: "+(hard?"Zorlayici":"Normal")+" | Kovulma: "+preemptions+" | En fazla yiyen: "+maxEating+"\n");for(Chicken c:chickens)b.append("Tavuk ").append(c.id).append(c.death>=0?" OLDU: "+c.death+" sn":" Hayatta").append(" | En az kalan deadline: ").append(c.minRemaining==Integer.MAX_VALUE?"-":c.minRemaining).append("\n");return b.toString();}
}
