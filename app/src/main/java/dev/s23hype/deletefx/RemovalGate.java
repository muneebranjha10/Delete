package dev.s23hype.deletefx;

/** Main-thread-only ownership of uninstall effects, independent of launcher view identity. */
final class RemovalGate {
 private boolean inFlight;
 private int activeId=-1;
 private final int[] completedIds=new int[8];
 private final long[] completedAt=new long[8];
 private int cursor;
 private long allUntil;
 RemovalGate(){java.util.Arrays.fill(completedIds,-1);}
 void begin(int id){inFlight=true;activeId=id;}
 void end(boolean removedOrAnimated,long now){
  if(!inFlight)return;
  if(removedOrAnimated){
   allUntil=Math.max(allUntil,now+2500);
   if(activeId>=0){completedIds[cursor]=activeId;completedAt[cursor]=now;cursor=(cursor+1)%completedIds.length;}
  }
  inFlight=false;activeId=-1;
 }
 boolean suppressNative(int id,long now){
  if(inFlight||now<allUntil)return true;
  if(id>=0)for(int i=0;i<completedIds.length;i++)if(completedIds[i]==id&&now-completedAt[i]<10000)return true;
  return false;
 }
 static final class Once {
  private boolean played;
  boolean hasPlayed(){return played;}
  void markPlayed(){played=true;}
 }
}
