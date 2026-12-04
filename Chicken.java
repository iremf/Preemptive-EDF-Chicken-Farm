public class Chicken extends Thread {
    enum State { FULL, HUNGRY, EATING, DEAD }
    final int id, C, T, S;
    final FeederMonitor monitor;
    State state = State.FULL;
    int food = 0, full, deadline = Integer.MAX_VALUE;
    int hungerStart = -1, minRemaining = Integer.MAX_VALUE, death = -1;

    Chicken(int id, int c, int t, int s, FeederMonitor monitor) {
        super("Tavuk-" + id); this.id=id; C=c; T=t; S=s; full=t; this.monitor=monitor;
    }
    // Her tavuk kendi is parçacığında bir saniyelik durum güncellemesini yapar.
    void update(int now) {
        if (state == State.DEAD) return;
        if (state == State.EATING) {
            food++;
            if (food >= C) { food=C; full=T; state=State.FULL; deadline=Integer.MAX_VALUE; hungerStart=-1; monitor.log(now,id,"TAM DOYDU"); return; }
        } else if (state == State.FULL) {
            if (--full <= 0) becomeHungry(now);
        }
        if ((state == State.HUNGRY || state == State.EATING)) {
            minRemaining=Math.min(minRemaining, Math.max(0,deadline-now));
            if (now >= deadline) { state=State.DEAD; death=now; monitor.log(now,id,"OLDU (deadline miss)"); }
        }
    }
    void becomeHungry(int now) { full=0; food=0; state=State.HUNGRY; hungerStart=now; deadline=now+S; }
    void preempt(int now) {
        full = (int)((long)food*T/C);
        monitor.log(now,id,"KOVULDU; kismi tokluk="+full+" sn");
        if (full>0) { state=State.FULL; deadline=Integer.MAX_VALUE; hungerStart=-1; }
        else { state=State.HUNGRY; } // Hiç yememişse önceki deadline korunur.
    }
    @Override public void run() { monitor.worker(this); }
}
