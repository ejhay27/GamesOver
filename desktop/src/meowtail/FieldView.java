package meowtail;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;

final class FieldView extends JPanel {
    final FieldInput input; final Timer timer; final BufferedImage frame=new BufferedImage(640,360,BufferedImage.TYPE_INT_RGB);
    boolean up,down,left,right;
    FieldView(FieldBattle battle,Sound sound,Runnable exit,Runnable restart){
        input=new FieldInput(battle,sound,exit,restart);setFocusable(true);
        timer=new Timer(40,e->{double dx=(right?1:0)-(left?1:0),dy=(down?1:0)-(up?1:0);input.tick(dx==0&&dy==0?input.joyX:dx,dx==0&&dy==0?input.joyY:dy);repaint();});timer.setCoalesce(true);
        MouseAdapter mouse=new MouseAdapter(){
            double x(MouseEvent e){return e.getX()*640.0/Math.max(1,getWidth());} double y(MouseEvent e){return e.getY()*360.0/Math.max(1,getHeight());}
            public void mousePressed(MouseEvent e){requestFocusInWindow();input.press(0,x(e),y(e));repaint();}public void mouseDragged(MouseEvent e){input.drag(0,x(e),y(e));}public void mouseReleased(MouseEvent e){input.release(0);}
        };addMouseListener(mouse);addMouseMotionListener(mouse);
        addKeyListener(new KeyAdapter(){public void keyPressed(KeyEvent e){if(input.loading()){if(e.getKeyCode()==KeyEvent.VK_ENTER)input.skipIntro();else if(e.getKeyCode()==KeyEvent.VK_ESCAPE)input.exit.run();return;}if(input.field.settingsOpen){if(e.getKeyCode()==KeyEvent.VK_ESCAPE)input.settings();return;}switch(e.getKeyCode()){
            case KeyEvent.VK_W,KeyEvent.VK_UP->up=true;case KeyEvent.VK_S,KeyEvent.VK_DOWN->down=true;case KeyEvent.VK_A,KeyEvent.VK_LEFT->left=true;case KeyEvent.VK_D,KeyEvent.VK_RIGHT->right=true;
            case KeyEvent.VK_1,KeyEvent.VK_2,KeyEvent.VK_3,KeyEvent.VK_4,KeyEvent.VK_5,KeyEvent.VK_6->input.field.use(e.getKeyCode()-KeyEvent.VK_1);
            case KeyEvent.VK_7,KeyEvent.VK_8->input.field.use(input.field.cats[0].ultimateSlot);
            case KeyEvent.VK_TAB,KeyEvent.VK_T->input.field.selectNext();case KeyEvent.VK_R->input.field.recover();case KeyEvent.VK_U->input.field.use(input.field.cats[0].ultimateSlot);
            case KeyEvent.VK_ESCAPE->{if(!input.field.ended)input.settings();}
        }}public void keyReleased(KeyEvent e){switch(e.getKeyCode()){case KeyEvent.VK_W,KeyEvent.VK_UP->up=false;case KeyEvent.VK_S,KeyEvent.VK_DOWN->down=false;case KeyEvent.VK_A,KeyEvent.VK_LEFT->left=false;case KeyEvent.VK_D,KeyEvent.VK_RIGHT->right=false;}}});
        setFocusTraversalKeysEnabled(false);addFocusListener(new FocusAdapter(){public void focusLost(FocusEvent e){up=down=left=right=false;input.release(input.stickId);}});
    }
    @Override public void addNotify(){super.addNotify();timer.start();SwingUtilities.invokeLater(this::requestFocusInWindow);}
    @Override public void removeNotify(){timer.stop();super.removeNotify();}
    @Override protected void paintComponent(Graphics g){Graphics2D logical=frame.createGraphics();if(input.loading())FieldArt.loading(logical,input.field,input.intro);else FieldArt.draw(logical,input.field,input.joyX,input.joyY,false);logical.dispose();g.drawImage(frame,0,0,getWidth(),getHeight(),null);}
}
