import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.nio.file.*;
import java.util.*;
import java.io.*;
import java.util.zip.*;
public class DemoCapture {
 static <T extends Component> java.util.List<T> find(Container p,Class<T> cls){var out=new ArrayList<T>();for(Component c:p.getComponents()){if(cls.isInstance(c))out.add(cls.cast(c));if(c instanceof Container d)out.addAll(find(d,cls));}return out;}
 static void edt(Runnable r)throws Exception{SwingUtilities.invokeAndWait(r);}
 static JButton btn(String s){return find(Desktop.frame,JButton.class).stream().filter(b->s.equals(b.getText())).findFirst().orElseThrow();}
 static void click(String s)throws Exception{edt(()->btn(s).doClick());}
 static void waitEnabled(String s)throws Exception{for(int i=0;i<80;i++){boolean[] b={false};edt(()->b[0]=btn(s).isEnabled());if(b[0])return;Thread.sleep(100);}throw new IOException("Timeout: "+s);}
 static void snap(Path dir,String name)throws Exception{Thread.sleep(350);Rectangle[] r={null};edt(()->{Point p=Desktop.frame.getLocationOnScreen();r[0]=new Rectangle(p.x,p.y,Desktop.frame.getWidth(),Desktop.frame.getHeight());});ImageIO.write(new Robot().createScreenCapture(r[0]),"png",dir.resolve(name+".png").toFile());}
 public static void main(String[] args)throws Exception{String mode=args[0];Path dir=Path.of(args[1]);Files.createDirectories(dir);Desktop.main(new String[0]);for(int i=0;i<100&&Desktop.frame==null;i++)Thread.sleep(50);Thread.sleep(800);
  if(mode.equals("password-generation")){
   click("Generate");snap(dir,"01");edt(()->{find(Desktop.frame,JSpinner.class).getFirst().setValue(48);find(Desktop.frame,JComboBox.class).getFirst().setSelectedItem("mixed");});click("Generate");snap(dir,"02");edt(()->{find(Desktop.frame,JSpinner.class).getFirst().setValue(64);find(Desktop.frame,JComboBox.class).getFirst().setSelectedItem("random");});click("Generate");snap(dir,"03");
  } else if(mode.equals("file-carving")){
   edt(()->{var t=find(Desktop.frame,JTextField.class);t.get(0).setText("sample.raw");t.get(1).setText("recovered");});snap(dir,"01");click("Recover files");waitEnabled("Recover files");snap(dir,"02");
  } else {
   edt(()->find(Desktop.frame,JTextField.class).getFirst().setText("sample.docx"));click("Inspect");waitEnabled("Inspect");snap(dir,"01");
   edt(()->{JTable t=find(Desktop.frame,JTable.class).getFirst();for(int i=0;i<t.getRowCount();i++){String k=t.getValueAt(i,0).toString();if(k.endsWith(":creator")){t.setValueAt("Replace",i,3);t.setValueAt("google.com",i,4);}if(k.endsWith(":description")){t.setValueAt("Remove",i,3);}}});snap(dir,"02");
   edt(()->{javax.swing.Timer timer=new javax.swing.Timer(150,null);timer.addActionListener(e->{for(Window w:Window.getWindows())if(w.isShowing()&&w instanceof JDialog d){var cs=find(d,JFileChooser.class);if(!cs.isEmpty()){JFileChooser c=cs.getFirst();c.setSelectedFile(Path.of("edited.docx").toAbsolutePath().toFile());timer.stop();c.approveSelection();return;}}});timer.start();SwingUtilities.invokeLater(()->btn("Export edited copy").doClick());});Thread.sleep(1800);waitEnabled("Export edited copy");if(!Files.exists(Path.of("edited.docx")))throw new IOException("Export not created");snap(dir,"03");
  } System.exit(0);
 }
}
