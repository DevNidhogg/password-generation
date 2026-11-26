import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.zip.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
public final class RegressionTest {
    static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
    static String extension(Path p){String n=p.getFileName().toString();return n.substring(n.lastIndexOf('.')+1);}
    public static void main(String[] args)throws Exception{
        PasswordGeneration.main(new String[]{"--self-test"});
        Path d=Files.createTempDirectory("regression-");try{
            for(String mode:List.of("ascii","mixed","random","greek","cyrillic","hebrew","arabic","custom")){int[] p=PasswordGeneration.pool(mode,"🦉é\u0301\n");check(Arrays.stream(p).distinct().count()==p.length,"duplicate pool");for(int n:List.of(1,32,4096)){String s=PasswordGeneration.generate(n,p);check(s.codePointCount(0,s.length())==n,"length");check(s.codePoints().allMatch(c->Arrays.stream(p).anyMatch(x->x==c)),"pool membership");}}
            check(PasswordGeneration.pool("ascii","").length==94,"ASCII count");
            System.out.println("PasswordGeneration: regression passed");
        }finally{try(var paths=Files.walk(d)){for(Path p:paths.sorted(Comparator.reverseOrder()).toList())Files.deleteIfExists(p);}}
    }
}
