import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.datatransfer.StringSelection;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.zip.CRC32;

/** Local desktop front end. All filesystem operations run outside the EDT. */
public final class Desktop {
    static final Color BG=new Color(20,25,34), FG=new Color(231,237,245), ACCENT=new Color(76, 188, 141);
    static JFrame frame;
    static JTextArea output(int rows){JTextArea a=new JTextArea(rows,50);a.setEditable(false);a.setLineWrap(true);a.setWrapStyleWord(true);a.setFont(new Font(Font.MONOSPACED,Font.PLAIN,14));return a;}
    static JPanel panel(){JPanel p=new JPanel(new BorderLayout(12,12));p.setBorder(BorderFactory.createEmptyBorder(18,18,18,18));return p;}
    static JPanel row(Component... items){JPanel p=new JPanel(new FlowLayout(FlowLayout.LEFT,8,5));for(Component c:items)p.add(c);return p;}
    static JButton button(String name,Runnable action){JButton b=new JButton(name);b.addActionListener(e->action.run());return b;}
    static void error(Throwable e){JOptionPane.showMessageDialog(frame,e.getMessage()==null?e.toString():e.getMessage(),"Operation failed",JOptionPane.ERROR_MESSAGE);}
    static Path choose(boolean directory,boolean save){JFileChooser c=new JFileChooser();if(directory)c.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);int r=save?c.showSaveDialog(frame):c.showOpenDialog(frame);return r==JFileChooser.APPROVE_OPTION?c.getSelectedFile().toPath():null;}
    static <T> void task(JButton b,Callable<T> job,java.util.function.Consumer<T> result){b.setEnabled(false);new SwingWorker<T,Void>(){protected T doInBackground()throws Exception{return job.call();}protected void done(){try{result.accept(get());}catch(Exception e){error(e.getCause()==null?e:e.getCause());}finally{b.setEnabled(true);}}}.execute();}
    static JPanel password(){JPanel p=panel(), top=new JPanel(new GridLayout(0,1));JSpinner n=new JSpinner(new SpinnerNumberModel(32,1,4096,1));JComboBox<String> mode=new JComboBox<>(new String[]{"ascii","mixed","random","greek","cyrillic","hebrew","arabic","custom"});JTextField custom=new JTextField(18);JTextArea secret=output(5);JLabel stats=new JLabel("Ready — passwords are never saved by this program.");
        JButton gen=button("Generate",()->{try{int[] pool=PasswordGeneration.pool((String)mode.getSelectedItem(),custom.getText());int length=(Integer)n.getValue();secret.setText(PasswordGeneration.generate(length,pool));stats.setText(String.format(Locale.ROOT,"%d code points | %d symbols | %.1f bits theoretical entropy",length,pool.length,length*Math.log(pool.length)/Math.log(2)));}catch(Exception ex){error(ex);}});
        top.add(row(new JLabel("Length"),n,new JLabel("Alphabet"),mode));top.add(row(new JLabel("Custom symbols"),custom));top.add(row(gen,button("Copy",()->{if(!secret.getText().isEmpty())try{Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(secret.getText()),null);stats.setText("Copied — clipboard history may retain the password.");}catch(Exception e){error(e);}}),button("Clear",()->{secret.setText("");stats.setText("Cleared from view; clipboard is not cleared.");})));top.add(stats);p.add(top,BorderLayout.NORTH);p.add(new JScrollPane(secret));p.add(new JLabel("ASCII is most compatible. Unicode may be rejected or normalized by other services."),BorderLayout.SOUTH);return p;}
    public static void main(String[] args){SwingUtilities.invokeLater(()->{try{UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");UIManager.put("control",BG);UIManager.put("nimbusBase",new Color(35,52,70));UIManager.put("nimbusLightBackground",new Color(29,36,47));UIManager.put("text",FG);UIManager.put("nimbusSelectedText",Color.WHITE);UIManager.put("nimbusSelectionBackground",new Color(45,88,128));UIManager.put("nimbusFocus",ACCENT);UIManager.put("defaultFont",new Font("SansSerif",Font.PLAIN,14));}catch(Exception ignored){}frame=new JFrame("Password Generation");frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);frame.setContentPane(password());frame.setSize(960,570);frame.setMinimumSize(new Dimension(820,490));frame.setLocationRelativeTo(null);frame.setVisible(true);});}
}
