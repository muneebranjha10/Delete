package dev.s23hype.deletefx;
public final class DialogMessageTest {
 public static void main(String[] args){
  check(DialogMessage.clean(null).equals(""));
  check(DialogMessage.clean("  Hello   world  ").equals("Hello world"));
  check(DialogMessage.clean("a\u202eb\nc").equals("abc"));
  check(DialogMessage.clean("x".repeat(100)).length()==60);
  check(DialogMessage.clean("🫧".repeat(100)).codePointCount(0,120)==60);
  System.out.println("DialogMessage tests passed");
 }
 private static void check(boolean ok){if(!ok)throw new AssertionError();}
}
