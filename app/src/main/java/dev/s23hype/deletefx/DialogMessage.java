package dev.s23hype.deletefx;
final class DialogMessage {
 static final int MAX=60;
 static String clean(String input){
  if(input==null)return "";
  StringBuilder out=new StringBuilder();int count=0;
  for(int i=0;i<input.length()&&count<MAX;){
   int cp=input.codePointAt(i);i+=Character.charCount(cp);
   if(Character.isISOControl(cp)||Character.getType(cp)==Character.FORMAT||Character.getType(cp)==Character.SURROGATE)continue;
   if(Character.isWhitespace(cp)||Character.isSpaceChar(cp))cp=' ';
   if(cp==' '&&(out.length()==0||out.charAt(out.length()-1)==' '))continue;
   out.appendCodePoint(cp);count++;
  }
  return out.toString().trim();
 }
 private DialogMessage(){}
}
