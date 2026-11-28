package dev.s23hype.deletefx;
public final class RemovalGateTest {
 public static void main(String[] args){
  RemovalGate g=new RemovalGate();
  check(!g.suppressNative(42,100));
  g.begin(42);check(g.suppressNative(42,200));check(g.suppressNative(999,200));
  RemovalGate.Once first=new RemovalGate.Once();check(!first.hasPlayed());first.markPlayed();check(first.hasPlayed());
  // Confirmation and package callbacks may arrive repeatedly; none reset the latch.
  check(first.hasPlayed());g.end(true,1000);g.end(true,1100);
  check(g.suppressNative(999,2000));check(g.suppressNative(42,4000));check(!g.suppressNative(999,4000));check(!g.suppressNative(42,11000));
  g.begin(43);RemovalGate.Once second=new RemovalGate.Once();check(!second.hasPlayed());g.end(false,12000);check(!g.suppressNative(43,12001));
  g.begin(44);g.end(true,13000);g.begin(45);g.end(true,14000);check(g.suppressNative(44,18000));check(g.suppressNative(45,18000));
  System.out.println("RemovalGate tests passed");
 }
 private static void check(boolean ok){if(!ok)throw new AssertionError();}
}
