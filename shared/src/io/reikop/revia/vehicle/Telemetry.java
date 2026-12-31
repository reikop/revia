// REVIA © 2026 reikop — https://github.com/reikop/revia
// Free for personal use, no redistribution: see LICENSE. Work by others: see NOTICE.md.
package io.reikop.revia.vehicle;

/** Packet observations only. No CAN writes, preferences, simulation or Android dependency. */
public final class Telemetry {
    public static final int STEERING=13,AMBIENT=14,POWER=15,TORQUE=16,BOOST=17;
    public static final int TPMS_FL=18,TPMS_FR=19,TPMS_RL=20,TPMS_RR=21;
    public static final int TCS=22,ESC=23,ABS=24,BAT_SOC=25,BAT_VOLTAGE=26,STEERING_SPEED=27,ELSD=28;
    public static final int INTAKE=29;
    /** Signals of the dashboard ported from the i30 PD build (sung9155/i30-pd-dashboard, MIT). Indexes match that build so
     *  its floating window and tiles compile unchanged; this Veloster N build fills only the first CORE signals, the rest
     *  never get a value here, are not offered in any list and read as a dash. */
    public static final int GEAR_SELECTOR=30,ODOMETER=31,ENGINE_LOAD=32,YAW=33,DRIVE_MODE=34,PARK_BRAKE=35;
    public static final int THROTTLE_POS=36,FUEL_RATE=37,RANGE=38,AVG_FUEL=39,TORQUE_CORR=40,TORQUE_FRICTION=41;
    public static final int SPARK=42,BRAKE_SWITCH=43,STEER_TORQUE=44,DOOR_DRIVER=45,WIPER=46,DOOR_PASSENGER=47,TRUNK=48,HOOD=49,TURN_LEFT=50,TURN_RIGHT=51,SHIFT_HINT=52,HEAD_LAMP=53,TAIL_LAMP=54,HIGH_BEAM=55,CLUTCH=56,FUEL_LEVEL=57,CAT_TEMP=58,ABS_LOAD=59;
    public static final int DPF_DP=60,DPF_TEMP=61,DPF_REGEN=62,DPF_TRIGGER=63,DPF_SINCE_KM=64,DPF_AVG_KM=65,CLUTCH_ODD=66,CLUTCH_EVEN=67,DPF_SOOT=68,EGT_CAT=69;
    public static final int TIRE_TEMP_FL=70,TIRE_TEMP_FR=71,TIRE_TEMP_RL=72,TIRE_TEMP_RR=73;
    public static final int DCT_LIFE_A_ODD=74,DCT_LIFE_A_EVEN=75,DCT_LIFE_B_ODD=76,DCT_LIFE_B_EVEN=77;
    public static final int MIL=78,ENGINE_RUNTIME=79,ENGINE_IDLE=80,ENGINE_DRIVE=81;
    /** Stable ID range used for saved telemetry selections. ELSD is reserved. */
    public static final int CORE=30;
    // Speed, engine, temperatures, chassis, tyres. Preserve the same ordering on every frame.
    private static final int[] LIVE={7,0,2,1,BAT_VOLTAGE,BAT_SOC,INTAKE,9,10,STEERING,STEERING_SPEED,11,12,
        TPMS_FL,TPMS_FR,TPMS_RL,TPMS_RR,3,4,5,6,TIRE_TEMP_FL,TIRE_TEMP_FR,TIRE_TEMP_RL,TIRE_TEMP_RR};
    static final int LIVE_COUNT=LIVE.length;
    public static int liveIds(Sample[] samples,int[] ids){
        int count=0;
        for(int id:LIVE){
            Sample s=samples[id];
            if(s!=null&&s.valid&&s.seen&&!s.stale&&!Float.isNaN(s.value)&&!Float.isInfinite(s.value))
                ids[count++]=id;
        }
        return count;
    }
    public static boolean tyreTemperature(int id){return id>=TIRE_TEMP_FL&&id<=TIRE_TEMP_RR;}
    public static boolean tyrePressure(int id){return id>=TPMS_FL&&id<=TPMS_RR;}
    /** Picker availability is independent of the BCM temperature setting. */
    public static boolean noSource(int s){return s!=DRIVE_MODE&&!tyreTemperature(s)&&(s<0||s>=CORE||s==ELSD);}   // the drive mode comes from the N-mode service (DriveModes)
    public static final float CLUTCH_WARM=150,CLUTCH_HOT=180;
    public static int clutchLevel(float t){return Float.isNaN(t)?0:t>=CLUTCH_HOT?2:t>=CLUTCH_WARM?1:0;}
    /** GPS speed calibration factor of the i30 PD build; always 1 here. */
    public static volatile float speedScale=1;
    public static final float BRAKING_BAR=3;
    public static boolean braking(float sw,float bar){return !Float.isNaN(sw)?sw>0:bar>BRAKING_BAR;}
    public static final String[] LABELS = {"엔진 회전수", "오일 온도", "냉각수 온도", "앞 왼쪽 휠", "앞 오른쪽 휠", "뒤 왼쪽 휠", "뒤 오른쪽 휠", "차량 속도", "EMS 기어", "스로틀", "브레이크 압력", "횡가속", "종가속", "조향각", "외기 온도", "출력", "토크", "부스트", "앞 왼쪽 공기압", "앞 오른쪽 공기압", "뒤 왼쪽 공기압", "뒤 오른쪽 공기압", "TCS", "ESC", "ABS", "배터리 SOC", "배터리 전압", "조향 속도", "e-LSD 수치", "흡기 온도", "변속 레버", "주행거리", "엔진 부하", "요레이트", "주행 모드", "주차 브레이크", "스로틀 개도", "순간 연료소모", "주행가능거리", "평균 연비", "보정 토크", "마찰 토크", "점화 시기", "브레이크 스위치", "조향 토크", "운전석 문", "와이퍼", "조수석 문", "트렁크", "후드", "좌 방향지시등", "우 방향지시등", "변속 권장", "전조등", "미등", "상향등", "클러치 (수동)", "연료 잔량", "촉매 온도", "절대 부하", "DPF 차압", "DPF 온도", "DPF 재생", "DPF 재생 트리거", "DPF 재생 후 거리", "DPF 평균 재생 간격", "DCT 홀수단 클러치 온도", "DCT 짝수단 클러치 온도", "DPF 포집량", "산화촉매 앞 배기 온도", "앞 왼쪽 타이어 온도", "앞 오른쪽 타이어 온도", "뒤 왼쪽 타이어 온도", "뒤 오른쪽 타이어 온도", "DCT 잔량 후보 A 홀수단", "DCT 잔량 후보 A 짝수단", "DCT 잔량 후보 B 홀수단", "DCT 잔량 후보 B 짝수단", "엔진 경고등", "엔진 가동 시간", "공회전 시간", "주행 시간"};
    public static final String[] UNITS = {"rpm", "°C", "°C", "km/h", "km/h", "km/h", "km/h", "km/h", "", "%", "bar", "G", "G", "°", "°C", "PS", "N·m", "bar", "psi", "psi", "psi", "psi", "", "", "", "%", "V", "°/s", "", "°C", "", "km", "%", "°/s", "", "", "%", "L/h", "km", "km/L", "%", "%", "°", "", "Nm", "", "", "", "", "", "", "", "", "", "", "", "", "%", "°C", "%", "kPa", "°C", "", "%", "km", "km", "°C", "°C", "g", "°C", "°C", "°C", "°C", "°C", "%", "%", "%", "%", "", "", "", ""};
    // Keep persisted IDs stable. e-LSD has an experimental CAN decoder, but no subscription on JSN.
    public static final String[] CORE_LABELS=new String[CORE-1+4];
    static{for(int i=0;i<CORE_LABELS.length;i++)CORE_LABELS[i]=LABELS[pickerSignal(i)];}
    public static int pickerSignal(int row){return row>=CORE-1?TIRE_TEMP_FL+row-(CORE-1):row<ELSD?row:row+1;}
    public static int pickerRow(int id){return tyreTemperature(id)?CORE-1+id-TIRE_TEMP_FL:id<0||id>=CORE||id==ELSD?-1:id<ELSD?id:id-1;}
    public static final long STALE_MS = 60000; // Live input cutoff. Dashboard displays can still show the last reading.
    public static final long HISTORY_MS=300000,HISTORY_STEP_MS=250;
    private final History[] history=new History[LABELS.length];
    /** Display orientation follows the driver's reported left/right convention. Raw SAS stays unchanged. */
    public static float displayValue(int signal,float raw){return signal==STEERING?(raw==0?0:-raw):raw;}
    public static final class Series {
        public final long[] times;
        public final float[] values;
        public final boolean[] valid,breakBefore;
        private int count;
        Series(int n){count=n;times=new long[n];values=new float[n];valid=new boolean[n];breakBefore=new boolean[n];}
        public int size(){return count;}
    }
    private static final class History {
        private static final int CAPACITY=(int)(HISTORY_MS/HISTORY_STEP_MS)+1;
        // Allocate 16 seconds per signal at a time. Keep blocks around on wrap so a
        // long trip never has to grow, copy or discard a running history.
        private static final int SIZE=Long.SIZE;
        private static final boolean[] VALID=new boolean[SIZE],CONTINUOUS=new boolean[SIZE];
        static { java.util.Arrays.fill(VALID,true); }
        private static final class Block {
            final long[] times;
            final float[] values;
            // One bit per slot. A valid update can still have a break inside its 250 ms bucket.
            long invalid,breaks;
            Block(int n){times=new long[n];values=new float[n];}
            void put(int i,long now,float value,boolean ok,boolean gap){
                times[i]=now;values[i]=value;
                long bit=1L<<i;
                invalid=ok?invalid&~bit:invalid|bit;
                breaks=gap||!ok?breaks|bit:breaks&~bit;
            }
            void copy(Series out,int from,int to,int n){
                System.arraycopy(times,from,out.times,to,n);
                System.arraycopy(values,from,out.values,to,n);
                System.arraycopy(VALID,0,out.valid,to,n);
                System.arraycopy(CONTINUOUS,0,out.breakBefore,to,n);
                // The common case is an unbroken block. Patch only the exceptional points.
                for(long bits=breaks>>>from;bits!=0;bits&=bits-1){
                    int i=Long.numberOfTrailingZeros(bits);
                    if(i>=n)break;
                    out.breakBefore[to+i]=true;
                    out.valid[to+i]=(invalid&(1L<<(from+i)))==0;
                }
            }
        }
        private final int capacity;
        private final Block[] blocks;
        History(int capacity){
            this.capacity=capacity;
            blocks=new Block[(capacity+SIZE-1)/SIZE];
        }
        // Only the latest short G or boost window survives when the graph tab comes and goes.
        History resized(int limit){
            History next=new History(limit);
            for(int n=Math.min(count,limit);n>0;n--){
                int at=(start+count-n)%capacity,i=at%SIZE;
                Block b=blocks[at/SIZE];
                next.add(b.values[i],(b.invalid&(1L<<i))==0,b.times[i]);
            }
            return next;
        }
        int start,count;
        private long time(int i){return blocks[i/SIZE].times[i%SIZE];}
        void add(float value,boolean ok,long now){
            ok=ok&&!Float.isNaN(value)&&!Float.isInfinite(value);
            boolean gap=false;
            if(count>0){
                int last=(start+count-1)%capacity,i=last%SIZE;
                Block prev=blocks[last/SIZE];
                long t=prev.times[i];
                if(now<t)return;
                if(now/HISTORY_STEP_MS==t/HISTORY_STEP_MS){
                    prev.put(i,now,value,ok,(prev.breaks&(1L<<i))!=0);
                    return;
                }
                gap=(prev.invalid&(1L<<i))!=0;
            }
            int at=(start+count)%capacity,b=at/SIZE;
            if(blocks[b]==null)blocks[b]=new Block(Math.min(SIZE,capacity-b*SIZE));
            blocks[b].put(at%SIZE,now,value,ok,gap);
            if(count==capacity)start=(start+1)%capacity;else count++;
            while(count>0&&time(start)<now-HISTORY_MS){start=(start+1)%capacity;count--;}
        }
        // Receipt times are monotone. Find the inclusive window even when the ring has
        // wrapped or a packet arrived between reading the frame clock and taking the lock.
        private int bound(long time,boolean upper){
            int lo=0,hi=count;
            while(lo<hi){
                int mid=(lo+hi)>>>1;
                long t=time((start+mid)%capacity);
                if(t<time||(upper&&t==time))lo=mid+1;
                else hi=mid;
            }
            return lo;
        }
        Series snapshot(long now,long window,Series out){
            int first=bound(now-window,false),n=bound(now,true)-first;
            if(out==null)out=new Series(n);
            int from=(start+first)%capacity,to=0;
            while(to<n){
                Block block=blocks[from/SIZE];
                int offset=from%SIZE,span=Math.min(n-to,block.times.length-offset);
                block.copy(out,offset,to,span);
                to+=span;from=(from+span)%capacity;
            }
            out.count=n;
            return out;
        }
    }
    /** Public snapshots always own exact-sized arrays. The renderer reuses one buffer across plots. */
    public Series history(int signal,long now,long window){
        return history(signal,now,window,null);
    }
    static Series plotBuffer(){return new Series(History.CAPACITY);}
    synchronized Series history(int signal,long now,long window,Series out){
        if(signal<0||signal>=LABELS.length||window<=0||window>HISTORY_MS)throw new IllegalArgumentException("history range");
        if(history[signal]!=null)return history[signal].snapshot(now,window,out);
        if(out==null)return new Series(0);
        out.count=0;
        return out;
    }
    public static final long LG_SPEED_MS=1500;
    private boolean lgSpeed,lgInput;
    private static final long GEN5_MS=1500;
    private boolean gen5Input;
    private int switchCode=-1, odometerTenths=-1;
    private long switchTime, odometerTime, gen5Time=-1;
    private int speedUnit=-1, rearView, rawSpeed;
    private final long[] counts=new long[LABELS.length];
    private final float[] values = new float[LABELS.length];
    private final long[] times = new long[LABELS.length];
    private final boolean[] valid = new boolean[LABELS.length], changed = new boolean[LABELS.length], seen = new boolean[LABELS.length];
    private long epoch,ptVersion,gfVersion,ptTime,gfTime,stdTime,lastComputedPt=-1,lastComputedGf=-1;
    private boolean ptValid,gfValid,stdSeen;
    private float inputRpm,inputTqi,inputAcor,inputStd,inputBoost,inputAmbient,friction;
    private float observedPreviousRpm=-1;
    private boolean observedTorqueValid;
    private final ThreadLocal<Calculation> calculation=new ThreadLocal<Calculation>();
    private static final class Calculation {
        long epoch,pt,gf,time;
        float power,torque,boost;
        boolean valid;
    }
    public static final class Sample {
        public final float value;
        public final long ageMs;
        public final boolean valid, changed, seen, stale;
        public Sample(float v, boolean ok, boolean diff, boolean received, boolean old,long age) {
            ageMs=age;value=v; valid=ok; changed=diff; seen=received; stale=old;
        }
    }
    private void put(int i, float v, boolean ok, long now) {
        changed[i] = ok && valid[i] && seen[i] && (now-times[i] <= STALE_MS || onChange(i)) && values[i] != v;
        counts[i]++; values[i]=v; valid[i]=ok; seen[i]=true; times[i]=now;
        int capacity=historySlots[i];
        if(capacity!=0){
            if(history[i]==null)history[i]=new History(capacity);
            history[i].add(v,ok,now);
        }
    }
    private final int[] historySlots=new int[LABELS.length];
    private EcoReadings eco;
    // Standalone model users (replays and previews) collect everything. The live shared input
    // can start from the floating service or REVIA, before any dashboard settings are read.
    public Telemetry(){this(true);}
    Telemetry(boolean collect){recording(collect,collect,collect);}
    synchronized void recording(boolean graphs,boolean gCircle,boolean economy){
        for(int i=0;i<history.length;i++){
            int seconds=0;
            if(i==11||i==12)seconds=gCircle?4:0;
            int slots=graphs?History.CAPACITY:seconds==0?0:seconds*1000/(int)HISTORY_STEP_MS+1;
            if(historySlots[i]==slots)continue;
            historySlots[i]=slots;
            if(history[i]!=null)history[i]=slots==0?null:history[i].resized(slots);
        }
        if(!economy)eco=null;
        else if(eco==null)eco=new EcoReadings();
    }
    synchronized void beginEcoSession(){if(eco!=null)eco.clear();}
    synchronized void ecoFrame(EcoReadings.Frame frame,long now){if(eco!=null)eco.copy(frame,now);}
    public synchronized void clear() {
        if(eco!=null)eco.clear();
        clearSignals();
    }
    synchronized void restartSamples(){
        if(eco!=null)eco.restartSamples();
        clearSignals();
    }
    // A non-JSN layout is valid only while its independent markers stay fresh.
    private long trialUntil=Long.MAX_VALUE;
    public synchronized void trialWindow(long until){trialUntil=until;}
    public synchronized void estimatedEngine(float rpm,float temp,float volts,long now,long until){
        trialUntil=until;
        put(0,rpm,rpm>0&&rpm<=9000,now);
        put(2,temp,temp>=-40&&temp<144,now);
        put(BAT_VOLTAGE,volts,volts>=6&&volts<=20,now);
    }
    // The TM preview only updates readings from the current validated group.
    public synchronized void tmBattery(byte[] battery,long now,boolean supplement){
        // Keep a single voltage source while the full automatic reader is active.
        if(!supplement)gen5Value(BAT_VOLTAGE,Gen5Can.batteryVolts(battery),now);
        gen5Value(BAT_SOC,Gen5Can.batterySoc(battery),now);
    }
    public synchronized void tmDrive(byte[] cluster,byte[] engine,byte[] oil,long now,boolean supplement){
        float rpm=Gen5Can.rpm(engine);
        boolean running=populated(engine)&&rpm>0&&rpm<=9000;
        if(!supplement){
            // The controller is a consistency check, never a fallback speed source.
            float speed=Gen5Can.speedKmh(cluster),ref=Gen5Can.controllerKmh(0x316,engine);
            boolean agrees=populated(cluster)&&populated(engine)&&Math.abs(speed-ref)<=5+ref*.1f;
            put(7,agrees?speed:0,agrees,now);
            put(0,running?rpm:0,running,now);
        }
        // A zero temperature code in a submitted report is unconfirmed, not a measured -40 °C.
        int raw=oil[4]&255;
        boolean available=running&&raw>0&&raw<255;
        put(1,available?raw*.75f-40:0,available,now);
    }
    public synchronized void tmEngine(byte[] engine,long now){
        boolean available=populated(engine);
        int temp=engine[1]&255;
        put(2,temp*.75f-48,available&&temp>=11&&temp<255,now);
        gen5Value(9,available?Gen5Can.pedalPercent(engine):Float.NaN,now);
    }
    // Losing a signal layout must not clear a separately received reversing-camera state.
    public synchronized void resetTrial(){
        int camera=rearView;
        clear();
        rearView=camera;
    }
    private void clearSignals(){
        trialUntil=Long.MAX_VALUE;
        gen5Input=false;gen5Time=-1;switchCode=odometerTenths=-1;
        lgInput=lgSpeed=false; speedUnit=-1; rearView=0; rawSpeed=0;
        lamps=0;
        tyreGeneration++;
        epoch++;ptValid=false;gfValid=false;stdSeen=false;lastComputedPt=-1;lastComputedGf=-1;
        calculation.remove();
        observedPreviousRpm=-1;observedTorqueValid=false;
        for(int i=0;i<LABELS.length;i++) { counts[i]=0; valid[i]=false; changed[i]=false; seen[i]=false; history[i]=null; }
    }
    /** My Car runs on the animation timer. Fill its reused buffer without allocating a full snapshot. */
    synchronized void carReadings(float[] valuesOut,long now) {
        valuesOut[0]=carValue(12,now,1000);
        valuesOut[1]=carValue(11,now,1000);
        valuesOut[2]=carValue(7,now,1500);
        valuesOut[3]=carValue(STEERING,now,1000);
    }
    private float carValue(int id,long now,long lifetime){
        return seen[id]&&valid[id]&&now>=times[id]&&now<trialUntil&&now-times[id]<lifetime?
            displayValue(id,values[id]):Float.NaN;
    }
    /** Sent only when it changes (the N-mode service's notice): it holds until the next notice or a reset, not an age. */
    private static boolean onChange(int i){return i==DRIVE_MODE;}
    // Half the signals have no source on this car. They share one sample instead of a new object each, every frame.
    private static final Sample NEVER=new Sample(0,false,false,false,false,Long.MAX_VALUE);
    public synchronized Sample sample(int i, long now) {
        return sampleLocked(i,now,false);
    }
    /** Display only. Never refresh a timestamp or synthesize history from a held reading. */
    synchronized Sample displaySample(int i,long now){
        return sampleLocked(i,now,true);
    }
    private Sample sampleLocked(int i,long now,boolean display){
        if(!seen[i])return NEVER;
        long age=Math.max(0,now-times[i]);
        boolean tyre=tyreTemperature(i),control=i>=TCS&&i<=ABS;
        long limit=tyre?TYRE_STALE_MS:control?CONTROL_MS:STALE_MS;
        if(trialUntil!=Long.MAX_VALUE&&(now>=trialUntil||now<times[i]||age>=(tyre?TYRE_STALE_MS:2000)))
            return new Sample(values[i],false,false,true,true,age);
        if(gen5Input && (now<times[i] || age>=GEN5_MS))
            return new Sample(values[i],false,false,true,true,age);
        // A periodic LG reading must also expire on displays that normally hold the last value.
        if(lgInput){
            long expiry=lgLimit(i);
            if(expiry>0&&age>=expiry)return new Sample(values[i],false,false,true,true,age);
        }
        boolean stale=age>=limit&&!onChange(i);
        return new Sample(values[i],valid[i]&&(!stale||display),changed[i]&&!stale,true,stale,age);
    }
    public Sample[] snapshot(long now) {
        Sample[] result=new Sample[LABELS.length];
        snapshot(now,result);
        return result;
    }
    synchronized void snapshot(long now,Sample[] result){
        for(int i=0;i<LABELS.length;i++)result[i]=sampleLocked(i,now,false);
    }
    /** Renderer-owned array. Held values have stale=true and must not drive measurements. */
    synchronized void displaySnapshot(long now,Sample[] result){
        for(int i=0;i<LABELS.length;i++)result[i]=sampleLocked(i,now,true);
    }
    public static String gearLabel(int raw) { return raw>=1&&raw<=6?String.valueOf(raw):"—"; }
    /** GEAR_SELECTOR value: 0=P 1=R 2=N 3=D 4=M. Never received on the Veloster N JSN path. */
    public static String selectorLabel(int code) { return code==0?"P":code==1?"R":code==2?"N":code==3?"D":code==4?"M":"—"; }
    /** Show a known selector position when the transmission provides no gear number. */
    public static String gearText(float gear,float sel,VehicleProfile prof) {
        boolean known=!Float.isNaN(gear)&&gear>=1&&gear<=prof.topGear;
        int code=Float.isNaN(sel)?-1:(int)sel;
        return code==0?"P":code==1?"R":code==2?"N":known?gearLabel((int)gear):selectorLabel(code);
    }
    public static String shiftHint(float hint) { return Float.isNaN(hint)||hint==0?"":(hint>0?"▲":"▼")+(int)Math.abs(hint); }
    public static String driveModeLabel(int code) { return DriveModes.label(code); }
    /** The stock N-mode service's drive mode (DriveMode.mCurrentDrviceMode). */
    public synchronized void driveMode(int oem,long now){int c=DriveModes.fromOem(oem);put(DRIVE_MODE,c,c>=0,now);}
    /** Text for enumerated signals; null means a plain number. */
    public static String label(int signal,float value) {
        if(signal==8)return gearLabel((int)value);
        if(signal==TCS||signal==ESC||signal==ABS)return value>0?"ACT":"IDLE";
        if(signal==GEAR_SELECTOR)return selectorLabel((int)value);
        if(signal==SHIFT_HINT)return value==0?"—":shiftHint(value);
        if(signal==DRIVE_MODE)return driveModeLabel((int)value);
        if(signal==PARK_BRAKE||signal==BRAKE_SWITCH||signal==TURN_LEFT||signal==TURN_RIGHT||signal==HEAD_LAMP||signal==TAIL_LAMP||signal==HIGH_BEAM)return value>0?"ON":"OFF";
        if(signal==DOOR_DRIVER||signal==DOOR_PASSENGER||signal==TRUNK||signal==HOOD)return value>0?"OPEN":"CLOSED";
        if(signal==CLUTCH)return value>0?"IN":"OUT";
        if(signal==MIL)return value!=0?"WARN":"OK";
        if(signal>=ENGINE_RUNTIME&&signal<=ENGINE_DRIVE)return timeLabel(value);
        return null;
    }
    public static String timeLabel(float sec){
        if(Float.isNaN(sec)||sec<0)return "—";
        int t=(int)sec,h=t/3600,m=(t%3600)/60,s=t%60;
        return h>0?io.reikop.revia.vehicle.Fmt.f("%d:%02d:%02d",h,m,s):io.reikop.revia.vehicle.Fmt.f("%d:%02d",m,s);
    }
    /** String.format(Locale.US,f,x) (through Fmt) without a lone minus on a value that rounds to zero; cached (it runs every frame). */
    private static final class Fmt{final String f,s;final int bits;Fmt(String f,int bits,String s){this.f=f;this.bits=bits;this.s=s;}}
    private static final Fmt[] FMT=new Fmt[1024];
    public static String format(String f,float x){
        int bits=Float.floatToIntBits(x),at=(f.hashCode()*31+bits*0x9E3779B1>>>12)&1023;Fmt e=FMT[at];
        if(e!=null&&e.bits==bits&&(e.f==f||e.f.equals(f)))return e.s;
        String s=format0(f,x);FMT[at]=new Fmt(f,bits,s);return s;
    }
    private static String format0(String f,float x){
        String s=io.reikop.revia.vehicle.Fmt.f(f,x);
        if(s.length()<2||s.charAt(0)!='-'||s.charAt(1)!='0')return s;
        int i=2;if(i<s.length()&&s.charAt(i)=='.')for(i++;i<s.length()&&s.charAt(i)=='0';i++);
        if(i<s.length()&&s.charAt(i)>='0'&&s.charAt(i)<='9')return s;
        return (f.contains("%+")?"+":"")+s.substring(1);
    }
    /** 6MT downshift targets from a ratio table: none is trusted for REVIA gearbox yet, so NaN (RevMatch uses
     *  the ratios learned while driving instead). */
    public static float[] mtDownshift(float kmh,float gear){return new float[]{Float.NaN,Float.NaN,Float.NaN};}
    public static float mtRpmIn(float kmh,int gear){return Float.NaN;}
    public static int mtGear(float rpm,float kmh){return 0;}
    /** Selector code to trust, or -1 (a 6MT has no lever). */
    public static int selector(float sel,float gear,VehicleProfile prof){return prof.trans==VehicleProfile.Trans.MT||Float.isNaN(sel)?-1:(int)sel;}
    /** Factor that pulls a G point back onto a circle of radius edge g. */
    public static float pinG(float lat,float lon,float edge){float g=(float)Math.hypot(lat,lon);return g>edge?edge/g:1;}
    /** Fallback dial scale for displays without an identified profile. */
    public VehicleProfile profile(){return VehicleProfile.DEFAULT;}
    private static long lgLimit(int signal){
        switch(signal){
            case 7:case BAT_VOLTAGE:return LG_SPEED_MS;
            case AMBIENT:return 30000;
            case GEAR_SELECTOR:case PARK_BRAKE:return 11000;
            case DOOR_DRIVER:case TAIL_LAMP:case DRIVE_MODE:return 3000;
            default:return 0;
        }
    }
    synchronized void lgValue(int signal,float value,long now){
        lgInput=true;
        boolean validValue=!Float.isNaN(value)&&!Float.isInfinite(value);
        put(signal,validValue?value:0,validValue,now);
    }
    /** LG cluster modes use a separate codebook. In particular, 4 is SNOW. */
    synchronized void lgDriveMode(int code,long now){
        lgValue(DRIVE_MODE,code==1?DriveModes.NORMAL:code==2?DriveModes.SPORT:
            code==3?DriveModes.ECO:Float.NaN,now);
    }
    synchronized void lgFuel(boolean low,long now){
        lgInput=true;fuelLampAt=now;
        lamps=(lamps&~LOW_FUEL)|(low?LOW_FUEL:0);
    }
    public synchronized void disableLgSpeed(){
        valid[7]=changed[7]=seen[7]=false;
    }
    /** LG periodic speed is already in km/h. No NMode unit frame. */
    public synchronized void lgSpeed(int raw,long now){
        lgInput=lgSpeed=true;
        put(7,raw,raw>=0&&raw<255,now);
    }
    /** VehicleInfo integer speed on a non-N unit. The user must confirm its source unit. */
    public synchronized void gen5Speed(int raw,boolean miles,long now){
        gen5Input=true;
        speedUnit=miles?1:0;
        put(7,miles?raw*1.609344f:raw,raw>=0&&raw<511,now);
    }
    /** Only complete, explicitly selected C7 tables enter here. Never feed N-mode or ignition state. */
    public synchronized void gen5Can(int address,byte[] b,long at,int speedAddress){
        gen5Input=true;
        gen5Time=at;
        if(address==speedAddress){
            if(address==0x4f1){
                speedUnit=Gen5Can.miles(b)?1:0;
                gen5Value(7,Gen5Can.speedKmh(b),at);
            }else if(address==0x316||address==0x112){
                speedUnit=0;
                gen5Value(7,Gen5Can.controllerKmh(address,b),at);
            }
        }
        switch(address){
            case 0x316: gen5Value(0,Gen5Can.rpm(b),at);break;
            case 0x329:
                gen5Value(9,Gen5Can.pedalPercent(b),at);
                gen5Value(THROTTLE_POS,Gen5Can.throttlePercent(b),at);break;
            case 0x549:
                gen5Value(BAT_SOC,Gen5Can.batterySoc(b),at);
                gen5Value(BAT_VOLTAGE,Gen5Can.batteryVolts(b),at);break;
            case 0x52a: gen5Value(GEAR_SELECTOR,Gen5Can.selector(b),at);break;
            case 0x044: gen5Value(AMBIENT,Gen5Can.ambientC(b),at);break;
            case 0x130: gen5Value(YAW,Gen5Can.yawDegreesPerSecond(b),at);break;
            case 0x386:
                for(int i=0;i<4;i++)gen5Value(3+i,Gen5Can.wheelKmh(b,i),at);
                break;
            case 0x2b0:
                float angle=Gen5Can.steeringDegrees(b);
                // A signed -1 can be a real angle, but an entirely unavailable packet cannot.
                if(b!=null && b.length==5 && (b[0]&b[1]&b[2]&b[3]&b[4])==-1)angle=Float.NaN;
                gen5Value(STEERING,angle,at);
                gen5Value(STEERING_SPEED,Gen5Can.steeringSpeed(b),at);break;
            case 0x220:
                gen5Value(10,Gen5Can.brakeBar(b),at);
                gen5Value(11,Gen5Can.accelerationG(b,false),at);
                gen5Value(12,Gen5Can.accelerationG(b,true),at);break;
            case 0x541: switchCode=Gen5Can.ignitionSwitch(b);switchTime=at;break;
            case 0x5b0: odometerTenths=Gen5Can.odometerTenths(b);odometerTime=at;break;
        }
    }
    private void gen5Value(int signal,float value,long at){
        boolean ok=!Float.isNaN(value);
        put(signal,ok?value:0,ok,at);
    }
    public synchronized int gen5Switch(long now){
        return now>=switchTime&&now-switchTime<GEN5_MS?switchCode:-1;
    }
    public synchronized int gen5Odometer(long now){
        return now>=odometerTime&&now-odometerTime<GEN5_MS?odometerTenths:-1;
    }
    public synchronized boolean gen5Receiving(long now){
        return gen5Time>=0&&now>=gen5Time&&now-gen5Time<GEN5_MS;
    }
    public synchronized void speed(int raw,long now) {
        lgSpeed=false;
        rawSpeed=raw;
        put(7,speedUnit==1?raw*1.609344f:raw,speedUnit>=0 && raw>=0 && raw<511,now);
    }
    public synchronized void units(byte[] b,long now) {
        speedUnit=b!=null && b.length>=3?(b[0]&1):-1;
        int unit=b!=null && b.length>=3?(b[0]>>1)&3:0;
        int raw=b!=null && b.length>=3?b[unit==2?2:1]&255:255;
        // JSN OEM ranges and offsets; the dashboard consistently shows Celsius.
        boolean ok=(unit==1&&raw<=100)||(unit==2&&raw<=180);
        put(AMBIENT,unit==2?(raw-40-32)*5f/9:raw-40,ok,now);
        if(!lgSpeed&&seen[7]) {
            // Unit events must not refresh the timestamp or reception count of old speed.
            values[7]=speedUnit==1?rawSpeed*1.609344f:rawSpeed;
            valid[7]=speedUnit>=0 && rawSpeed>=0 && rawSpeed<511;
            changed[7]=false;
        }
    }
    public synchronized String diagnostics(long now) {
        StringBuilder s=new StringBuilder("unit=").append(lgSpeed?"LG-km/h":String.valueOf(speedUnit));
        for(int i=0;i<CORE;i++)s.append(" ").append(i).append(":").append(counts[i])
            .append("/").append(seen[i]?now-times[i]:-1).append("ms/").append(sample(i,now).valid?"valid":"unknown");
        return s.toString();
    }
    /** The rear camera is showing (PGS view 1 or 3). */
    public synchronized boolean rearCamera(){return rearView==1||rearView==3;}
    public synchronized void rearView(int view) {
        rearView=view;
        if(view==1 || view==3) { valid[8]=false;changed[8]=false; }
        // A clear event alone cannot resurrect a previously received gear.
    }
    public synchronized void additional(byte[] b,long now) {
        // Only the verified 19 / 40-byte layouts carry gear, pedal, brake and steering. Any other reply (the i30 PD build
        // saw a 41-byte one whenever an N-mode app asked, which blanked its gear every 2 s; sung9155/i30-pd-dashboard
        // v1.17.3) is ignored rather than taken as "no data": the last values stay and go stale on their own. A null
        // reply still clears them.
        if(b!=null && b.length!=19 && b.length!=40)return;
        pressures(b,now);
        if(b==null){   // an explicit empty reply still means "no data"
            for(int i=8;i<=10;i++)put(i,0,false,now);
            put(STEERING,0,false,now);
            return;
        }
        int gear=b[4];
        int throttle=((b[6]&255)<<8)|(b[7]&255);
        int brake=b.length==19?b[0]:((b[0]&255)<<8)|(b[1]&255);
        put(8,gear,gear>=1 && gear<=6 && b[5]!=1 && rearView!=1 && rearView!=3,now); // Verified manual forward gears only.
        put(9,Math.min(100,throttle*0.3906f),throttle!=65535,now);
        put(10,b.length==19?brake:brake*0.1f,brake>=0 && brake!=65535,now);
        if(b.length==40){
            int angle=((b[20]&255)<<8)|(b[21]&255);
            put(STEERING,(short)angle*0.1f,true,now);
        }
    }
    public static final int ABS_WARN=1,TCS_OFF=2,ENGINE_LAMP=4,LOW_FUEL=8;
    private static final long CONTROL_MS=2000;
    private int lamps;
    private long absAt,engineLampAt,fuelLampAt;
    /** Last lamp state, for display only. A new message replaces its own bits, even after a gap. */
    synchronized int displayWarningLamps(long now){return lgInput?warningLamps(now):lamps;}
    /** The JSN gateway's separate lamp messages. Zero also covers an unavailable signal. */
    public synchronized int warningLamps(long now){
        int result=0;
        if(now>=absAt&&now-absAt<CONTROL_MS)result|=lamps&(ABS_WARN|TCS_OFF);
        if(now>=engineLampAt&&now-engineLampAt<CONTROL_MS)result|=lamps&ENGINE_LAMP;
        if(now>=fuelLampAt&&now-fuelLampAt<(lgInput?11000:CONTROL_MS))result|=lamps&LOW_FUEL;
        return result;
    }
    // Passive CAN messages after a product-specific slot and length check. PD field
    // evidence: sung9155/i30-pd-dashboard (MIT), i30pd_port/HSCAN_DECODE.md.
    // No NMode estimates, gearbox inference or warning-lamp decisions on these cars.
    private static int le16(byte[] b,int at){return (b[at]&255)|((b[at+1]&255)<<8);}
    private static boolean populated(byte[] b){
        int any=0,all=255;
        for(byte v:b){any|=v&255;all&=v&255;}
        return any!=0 && all!=255;
    }
    // Return true for validated messages that can also update the driving view.
    public synchronized boolean trialCan(int id,byte[] b,long now){
        if(b==null)return false;
        int dlc=id==0x4f1?4:id==0x2b0?5:id==0x200||id==0x593?6:8;
        if(b.length!=dlc)return false;
        boolean present=populated(b);
        switch(id){
            case 0x4f1: { // CLU11, including the two fractional bits
                int raw=le16(b,1)&511;
                float speed=(raw*.5f+((b[0]>>6)&3)*.125f)*((b[2]&2)==0?1f:1.609344f);
                put(7,speed,raw!=511,now);
                if(eco!=null)eco.cluster(raw!=511?speed:Float.NaN,now);
                return true;
            }
            case 0x316: {
                int rpm=le16(b,2);
                put(0,rpm*.25f,present&&rpm<65535,now);
                if(eco!=null)eco.engine(present?rpm:65535,now);
                break;
            }
            case 0x329: {
                int temp=b[1]&255,pedal=b[6]&255;
                put(2,temp*.75f-48,present&&temp<255,now);
                put(9,pedal*.390625f,present&&pedal<255,now);
                if(eco!=null)eco.pedal(present?pedal:255,now);
                return present&&pedal<255;
            }
            case 0x545: {
                int raw=b[3]&255;
                put(BAT_VOLTAGE,raw*.1f,raw>=60&&raw<=200,now);
                break;
            }
            case 0x547: {
                int raw=b[2]&255;
                put(INTAKE,raw*.75f-48,present&&raw<255,now);
                break;
            }
            case 0x220: {
                int lat=le16(b,0)&2047,lon=le16(b,1)>>5,bar=(le16(b,3)>>2)&4095;
                boolean pressure=present&&(b[4]&128)==0&&bar<4095;
                put(10,bar*.1f,pressure,now);
                put(11,(lat-1023)*.01f/9.80665f,present&&(b[1]&16)==0&&lat<2047,now);
                put(12,(lon-1023)*.01f/9.80665f,present&&(b[3]&2)==0&&lon<2047,now);
                return pressure;
            }
            case 0x2b0: {
                int angle=(short)le16(b,0),speed=b[2]&255;
                boolean ok=present&&Math.abs(angle)<32767;
                put(STEERING,angle*.1f,ok,now);
                put(STEERING_SPEED,speed*4,present&&speed<255,now);
                return ok;
            }
            case 0x593: {
                int unit=(b[1]>>3)&3;
                boolean active=(b[1]&7)==1&&unit<3;
                float factor=unit==1?.7251887f:unit==2?1.4503774f:1f;
                for(int i=0;i<4;i++){
                    int raw=b[2+i]&255;
                    float psi=raw*factor;
                    put(TPMS_FL+i,psi,active&&raw>0&&raw<255&&psi<=100,now);
                }
                break;
            }
            case 0x386:
                for(int i=0;i<4;i++){
                    int raw=le16(b,2*i)&16383;
                    put(3+i,raw*.03125f,raw<16352,now);
                }
                break;
            case 0x541: return present;
            case 0x200: if(eco!=null)eco.fuel(le16(b,0),now);break;
            case 0x50c: if(eco!=null)eco.tripComputer(b,now);break;
        }
        return false;
    }
    /** Only new IL frames from the JSN HSCAN bridge. No cached getter polling. */
    public synchronized void hscanJsn(int cid,int funcLow,byte[] b,long now){
        if(cid!=0xc7||(funcLow&0x80)!=0||b==null)return;
        if(eco!=null)eco.accept(funcLow,b,now);
        if(funcLow==0x5d&&b.length==4){ // TCS15: ABS_W_LAMP and TCS_OFF_LAMP. Never use TCS11 activity as a fault.
            lamps&=~(ABS_WARN|TCS_OFF);
            if((b[0]&255)!=255){
                if((b[0]&1)!=0)lamps|=ABS_WARN;
                if((b[0]&6)==2)lamps|=TCS_OFF;
            }
            absAt=now;
        }else if(funcLow==0x22&&b.length==8){ // EMS14 L_MIL
            lamps=(lamps&~ENGINE_LAMP)|((b[0]&255)!=255&&(b[0]&2)!=0?ENGINE_LAMP:0);
            engineLampAt=now;
        }else if(funcLow==0x12&&b.length==8){ // CLU13 LowfuelWarn is not a volume.
            lamps=(lamps&~LOW_FUEL)|((b[0]&3)==1?LOW_FUEL:0);
            fuelLampAt=now;
        }else if(funcLow==0x07&&b.length==8){
            int soc=b[2]&255,voltage=((b[4]&63)<<8)|(b[3]&255);
            boolean sensorOk=(b[6]&0x80)==0&&(b[7]&0x80)==0;
            put(BAT_SOC,soc,sensorOk&&soc<=100,now);
            put(BAT_VOLTAGE,voltage*0.001f+6,sensorOk&&voltage<=12000,now);
        }else if(funcLow==0x53&&b.length==5){
            int raw=b[2]&255;put(STEERING_SPEED,raw*4,raw<255,now);
        }else if(funcLow==0x23&&b.length==8){
            // JSN/Manual DBC call CAN 0x547 EMS15; AiM names its byte2 ECU_IAT.
            // 255 is conservatively withheld until validity is checked on this car.
            int raw=b[2]&255;put(INTAKE,raw*0.75f-48,raw<255,now);
        }else if(funcLow==0x6e&&b.length==8){
            // WHL_SPD11: LE14 per wheel; upper bits carry counters/checksum, not speed.
            for(int i=0;i<4;i++){
                float kmh=Gen5Can.wheelKmh(b,i);
                put(3+i,kmh,!Float.isNaN(kmh),now);
            }
        }else if(funcLow==0x5a&&b.length==8){
            boolean allFF=true;for(byte v:b)if(v!=(byte)255)allFF=false;
            put(TCS,(b[1]>>1)&1,!allFF,now);put(ESC,(b[1]>>6)&1,!allFF,now);put(ABS,(b[1]>>2)&1,!allFF,now);
        }
    }
    /** Explicit CAN-ID input only. No MICOM function has been mapped to e-LSD yet.
     * Retains the candidate scaled number without inventing a percent/current/torque unit. */
    public synchronized void canFrame(int canId,byte[] b,long now){
        if(canId!=0x3f0||b==null||b.length!=8)return;
        int raw=(b[1]&255)|((b[2]&255)<<8);
        put(ELSD,raw*0.1f,raw!=65535,now);
    }
    // The app loads the local BCM setting before starting the receiver. A generation change cancels pending replies.
    private boolean tyreEnabled;
    private long tyreGeneration,tyreStopped=-1;
    public synchronized void endTyreSession(long session){
        if(session==tyreGeneration)tyreStopped=session;
    }
    public synchronized boolean tyreStopped(){return tyreStopped==tyreGeneration;}
    public synchronized boolean hasTyreTemperature(long now){
        for(int i=TIRE_TEMP_FL;i<=TIRE_TEMP_RR;i++)
            if(seen[i]&&valid[i]&&now>=times[i]&&now-times[i]<TYRE_STALE_MS)return true;
        return false;
    }
    private static final long TYRE_STALE_MS=30000;
    public synchronized void enableTyreTemperature(boolean enabled){
        if(tyreEnabled==enabled)return;
        tyreEnabled=enabled;
        tyreGeneration++;
        for(int i=TIRE_TEMP_FL;i<=TIRE_TEMP_RR;i++){
            valid[i]=seen[i]=changed[i]=false;
            history[i]=null;
        }
    }
    public synchronized boolean tyreEnabled(){return tyreEnabled;}
    public synchronized long tyreSession(){return tyreEnabled?tyreGeneration:-1;}
    public synchronized boolean hasTyrePressure(long now){
        for(int i=TPMS_FL;i<=TPMS_RR;i++)
            if(seen[i]&&valid[i]&&values[i]>0&&now>=times[i]&&now-times[i]<STALE_MS)return true;
        return false;
    }
    /** Shared 23-byte BCM C00B layout. Offsets after the positive response header are
     *  5/9/13/17 in FL, FR, RR, RL order. Never substitute pressure or ambient temperature. */
    public synchronized boolean tyreReply(long session,byte[] b,long now){
        if(!tyreEnabled||session!=tyreGeneration||b==null||b.length!=23||
            b[0]!=0x62||(b[1]&255)!=0xc0||b[2]!=0x0b)return false;
        for(int wheel=0;wheel<4;wheel++){
            int offset=8+4*(wheel<2?wheel:5-wheel);
            int raw=b[offset]&255;
            boolean ok=raw!=0&&raw!=255;
            put(TIRE_TEMP_FL+wheel,ok?raw-50:0,ok,now);
        }
        return true;
    }

    /** PD header and per-wheel status from i30pd_port/OBD_PROBE.md (2026-11-12).
     * SIGNALS.md (2026-11-18) corrects rear order to RR, RL, matching the shared layout. */
    public synchronized boolean pdTyreReply(long session,byte[] b,long now){
        if(b==null||b.length!=23||b[3]!=-1||b[4]!=-1||b[5]!=0||b[6]!=0)return false;
        for(int i=7;i<23;i+=4)if(b[i+2]!=1||b[i+3]!=0)return false;
        return tyreReply(session,b,now);
    }

    private void pressures(byte[] b,long now){
        // Captured NAdd40: status22, unit23, FL/FR/RL/RR BE16 at28..35.
        // Only status1/unit0 has been corroborated against this vehicle's cluster (psi).
        boolean known=b!=null&&b.length==40&&b[22]==1&&b[23]==0;
        for(int i=0;i<4;i++){
            int raw=known?((b[28+2*i]&255)<<8)|(b[29+2*i]&255):511;
            // Conservative display bound, not an asserted OEM validity enum.
            put(TPMS_FL+i,raw,known&&raw<=100,now);
        }
    }
    public synchronized void rpm(byte[] b, long now) {
        ptVersion++;ptTime=now;
        if(b==null || b.length<8) { ptValid=false;put(0,0,false,now);invalidateComputed(now);return; }
        int raw=((b[1]&255)<<8)|(b[2]&255);
        // OEM onPowerTorqueTurboBoostBitMasking: unsigned big-endian * 0.25.
        // 0xffff conservatively suppressed; protocol validity is not fully documented.
        put(0,raw*0.25f,raw!=65535,now);
        ptValid=raw!=65535;
        inputRpm=raw*0.25f;inputAcor=(b[0]&255)*0.390625f;inputTqi=(b[3]&255)*0.390625f;
        inputAmbient=(float)(((b[4]>>2)&31)*10.731613+458.98);
        inputBoost=(float)((((b[5]&255)<<4)|((b[6]>>4)&15))*1.322);
        if((b[4]&3)==3){
            inputStd=(((b[6]&15)<<2)|((b[7]>>6)&3))*10f;stdTime=now;stdSeen=inputStd>0;
        }
        if(!ptValid)invalidateComputed(now);
    }
    public synchronized void temperatures(byte[] b, long now) {
        for(int i=0;i<2;i++) {
            int raw=b!=null && b.length>=2 ? b[i]&255 : 255;
            // OEM onOilCoolantTemperatureBitMasking explicitly rejects 0xff.
            put(i+1,raw*0.75f-(i==0?40:48),raw<255,now);
        }
    }
    /** Return this packet’s valid lateral G before the graph history coalesces samples. */
    public synchronized float gforce(byte[] b,long now) {
        gfVersion++;gfTime=now;gfValid=b!=null&&b.length>=8;
        if(gfValid)friction=(b[3]&255)*0.390625f;else invalidateComputed(now);
        for(int axis=0;axis<2;axis++) {
            if(b==null || b.length<8) { put(11+axis,0,false,now);continue; }
            int offset=axis==0?0:4;
            int raw=((b[offset]&255)<<8)|(b[offset+1]&255);
            int status=(b[2]>>(axis*4))&15;
            float value=(float)(raw*0.000127465-4.17677312);
            if(axis==1)value=-value; // OEM longitudinal sign inversion.
            // Status 0 is observed in retained normal data; other states remain unknown.
            put(11+axis,value,status==0 && raw!=65535,now);
        }
        return valid[11]?values[11]:Float.NaN;
    }
    private void invalidateComputed(long now){for(int i=POWER;i<=BOOST;i++)put(i,0,false,now);}
    private static boolean close(float a,float b){return !Float.isNaN(a)&&!Float.isInfinite(a)&&Math.abs(a-b)<=Math.max(0.0001f,Math.abs(b)*0.00001f);}
    /** Called at the start of OEM calculation, capturing the actual input generation. */
    public synchronized void beginComputed(float rpm,float tqi,float acor,float standard,float boost,float ambient){
        Calculation c=new Calculation();c.epoch=epoch;c.pt=ptVersion;c.gf=gfVersion;
        c.time=Math.min(ptTime,Math.min(gfTime,stdTime));
        c.valid=ptValid&&gfValid&&stdSeen&&close(rpm,inputRpm)&&close(tqi,inputTqi)&&close(acor,inputAcor)
            &&close(standard,inputStd)&&close(boost,inputBoost)&&close(ambient,inputAmbient);
        float rawTorque=(acor-friction)*standard/100;
        c.power=Math.max(0,(float)(rawTorque*((double)rpm/716.2/9.81)));
        c.torque=rawTorque<5.5f?0:rawTorque;
        float pressure=(float)(((double)boost-1.333*ambient)/10);
        c.boost=pressure<5.5f?0:pressure;
        calculation.set(c);
    }
    /** Receives instantaneous validated OEM outputs, never the peak/total log fields. */
    public synchronized void computed(float power,float torque,float boostKpa){
        Calculation c=calculation.get();calculation.remove();
        if(c==null||!c.valid||c.epoch!=epoch||c.pt!=ptVersion||c.gf!=gfVersion
                ||(c.pt==lastComputedPt&&c.gf==lastComputedGf))return;
        // Matching power also checks the friction sample used by the native calculation.
        // OEM startup/low-RPM policy may independently zero torque and boost.
        if(!close(power,c.power)||!(torque==0||close(torque,c.torque))||!(boostKpa==0||close(boostKpa,c.boost)))return;
        lastComputedPt=c.pt;lastComputedGf=c.gf;
        put(POWER,power,true,c.time);put(TORQUE,torque,true,c.time);put(BOOST,boostKpa/100,true,c.time);
    }
    /** Standalone calculation from received source frames, using the captured OEM formula.
     * No cached OEM app fields, peak values or synthetic receipts are involved. */
    public synchronized void calculateObserved(long now){
        if(!ptValid||!gfValid||!stdSeen||now-ptTime>=STALE_MS||now-gfTime>=STALE_MS||now-stdTime>=STALE_MS)return;
        if(ptVersion==lastComputedPt&&gfVersion==lastComputedGf)return;
        beginComputed(inputRpm,inputTqi,inputAcor,inputStd,inputBoost,inputAmbient);
        Calculation c=calculation.get();if(c==null||!c.valid)return;
        float torque=c.torque,boost=c.boost;
        if(inputRpm!=observedPreviousRpm){
            observedTorqueValid=!(inputRpm<=300||(observedPreviousRpm<inputRpm&&inputRpm<400));
        }
        if(!observedTorqueValid){torque=0;boost=0;}
        observedPreviousRpm=inputRpm;
        computed(c.power,torque,boost);
    }
    public synchronized void wheels(byte[] b, long now) {
        for(int i=0;i<4;i++) {
            int raw=b!=null && b.length>=8 ? ((b[2*i]&255)<<8)|(b[2*i+1]&255) : 65535;
            float speed=raw*0.03125f;
            // OEM uses this factor, then rejects aggregate speeds >=511. Apply
            // that range conservatively per wheel; this is not the cluster speed.
            put(i+3,speed,speed<511,now);
        }
    }
}
