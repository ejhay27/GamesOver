package meowtail;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
import java.util.List;

public class Window extends JFrame {
    static final Color green = Art.color("#24342a");
    static final Color panel = Art.color("#2c4032");
    static final Color gold = Art.color("#e5d3a7");
    static final Color cream = Art.color("#eee8d4");
    final Game game;
    final Shop shop;
    final Sound sound = new Sound();
    Map<String, Object> data;
    final Choice player = new Choice(0);
    final Choice enemy = new Choice(1);
    int difficulty = 0;
    int mode=0, selectedArena=-1;
    int side = 0;
    int scene = 0;
    boolean auto = false;
    boolean myCats = false;
    boolean busy = false;
    boolean skillMenu = false;
    boolean ultimateMenu = false;
    boolean chatOpen = false;
    String screen = "home";
    String message = "";
    String shopBack = "home";
    Battle battle;
    Map<String, Object> shown;
    Map<String, Object> fx;
    long fxStart = 0;
    javax.swing.Timer repaintTimer;
    javax.swing.Timer musicTimer;

    static class Choice {
        int cat;
        String name;
        int[] skills = Shop.starters.clone();
        int[] ults = {-1, -1};
        String[] custom = {"Custom Paw 1", "Custom Paw 2", "Custom Paw 3", "Custom Paw 4", "Custom Paw 5", "Custom Paw 6"};
        int[] damage = {300, 400, 250, 250, 250, 250};
        int[] mana = {60, 80, 50, 50, 50, 50};
        int passive = -1;

        Choice(int i) {
            cat = i;
            name = Game.names[i];
        }
    }

    public Window(Shop shop) {
        super("Meowtail");
        this.shop = shop;
        game = new Game(shop);
        data = game.handle(args("action", "state"));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(820, 500));
        setSize(1024, 620);
        setLocationRelativeTo(null);
        home();
        repaintTimer = new javax.swing.Timer(40, (e)->{
            if (isShowing() && (screen.equals("home") || screen.equals("battle"))) getContentPane().repaint();
        });
        repaintTimer.setCoalesce(true);
        repaintTimer.start();
        musicTimer = new javax.swing.Timer(500, (e)->sound.setBattle(screen.equals("battle")||screen.equals("field")));
        musicTimer.start();
    }

    static Map<String, String> args(String... values) {
        Map<String, String> m = new HashMap<>();
        for (int i = 0; i < values.length; i += 2) m.put(values[i], values[i + 1]);
        return m;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> map(Object o) {
        return (Map<String, Object>)o;
    }

    static int num(Map<String, Object> m, String k) {
        return ((Number)m.get(k)).intValue();
    }

    static String text(Map<String, Object> m, String k) {
        return String.valueOf(m.get(k));
    }

    static boolean yes(Map<String, Object> m, String k) {
        return Boolean.TRUE.equals(m.get(k));
    }

    JButton button(String name, Runnable action) {
        JButton b = new JButton(name);
        b.setBackground(panel);
        b.setForeground(cream);
        b.setFont(new Font("SansSerif", Font.BOLD, 15));
        b.setFocusPainted(false);
        b.setBorder(new CompoundBorder(new LineBorder(Art.color("#788b70")), new EmptyBorder(8, 12, 8, 12)));
        b.addActionListener((e)->action.run());
        return b;
    }

    JButton primary(String name, Runnable action) {
        JButton b = button(name, action);
        b.setBackground(gold);
        b.setForeground(green);
        return b;
    }

    JLabel label(String s, int size) {
        JLabel l = new JLabel(s);
        l.setForeground(cream);
        l.setFont(new Font("SansSerif", Font.BOLD, size));
        return l;
    }

    JPanel box(LayoutManager lm) {
        JPanel p = new JPanel(lm);
        p.setBackground(green);
        return p;
    }

    void setPage(String name, JPanel p) {
        screen = name;
        scene++;
        sound.setRock(false);
        sound.setBattle(name.equals("battle")||name.equals("field"));
        setContentPane(p);
        revalidate();
        repaint();
    }

    JPanel header(String title, Runnable back) {
        JPanel p = box(new BorderLayout(15, 0));
        p.setBorder(new EmptyBorder(12, 18, 12, 18));
        p.add(button("< Back", back), BorderLayout.WEST);
        p.add(label(title, 23), BorderLayout.CENTER);
        if (title.equals("Meowtore")) { JLabel money=label(""+shop.getCoins(),15); BufferedImage coin=new BufferedImage(20,20,BufferedImage.TYPE_INT_ARGB);Graphics2D cg=coin.createGraphics();Art.coin(cg,10,10,9);cg.dispose();money.setIcon(new ImageIcon(coin));money.setIconTextGap(6);p.add(money,BorderLayout.EAST); }
        return p;
    }

    void error(Exception ex) {
        java.awt.Window active = KeyboardFocusManager.getCurrentKeyboardFocusManager().getActiveWindow();
        JRootPane root = active instanceof JDialog && active.isShowing() && ((JDialog) active).getOwner() == this
                ? ((JDialog) active).getRootPane() : getRootPane();
        Component oldGlass = root.getGlassPane();
        Component oldFocus = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        JPanel overlay = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(12, 22, 16, 120));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlay.setOpaque(false);
        overlay.setName("noticeOverlay");
        overlay.setFocusCycleRoot(true);
        overlay.addMouseListener(new java.awt.event.MouseAdapter() {});
        overlay.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {});
        overlay.addMouseWheelListener(e -> e.consume());

        JPanel holder = box(new BorderLayout(0, 18));
        holder.setName("noticeBox");
        holder.setBackground(panel);
        holder.setBorder(new CompoundBorder(new LineBorder(Art.color("#65775d")),
                new EmptyBorder(24, 26, 20, 26)));
        JLabel text = label("<html><div style='width:220px;text-align:center'>"
                + safeText(ex.getMessage() == null ? "Something went wrong." : ex.getMessage())
                + "</div></html>", 15);
        text.setHorizontalAlignment(SwingConstants.CENTER);
        holder.add(text, BorderLayout.CENTER);

        Runnable close = () -> {
            overlay.setVisible(false);
            root.setGlassPane(oldGlass);
            if (oldFocus != null) oldFocus.requestFocusInWindow();
        };
        JButton closeButton = primary("Close", close);
        closeButton.setName("noticeClose");
        holder.add(closeButton, BorderLayout.SOUTH);
        overlay.add(holder);
        overlay.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("ESCAPE"), "closeNotice");
        overlay.getActionMap().put("closeNotice", new AbstractAction() {
            @Override
            public void actionPerformed(java.awt.event.ActionEvent e) {
                close.run();
            }
        });
        root.setGlassPane(overlay);
        overlay.setVisible(true);
        closeButton.requestFocusInWindow();
    }

    void home() {
        busy=false;
        JPanel p=new JPanel(null){
            @Override protected void paintComponent(Graphics raw){super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();g.scale(getWidth()/640.,getHeight()/360.);HomeArt.draw(g,System.currentTimeMillis(),player.cat,shop.skin(),player.name,shop.getCoins(),false);g.dispose();}
            @Override public void doLayout(){for(int i=0;i<getComponentCount();i++){Component v=getComponent(i);int x=i==6?350:27,y=i==6?105:97+i*37,w=i==6?210:166,h=i==6?165:30;v.setBounds((int)(x*getWidth()/640.),(int)(y*getHeight()/360.),(int)(w*getWidth()/640.),(int)(h*getHeight()/360.));}}
        };
        String[] names={"Play","My Cats","Meowtore","Rewards","Settings","Exit"};
        Runnable[] actions={()->{myCats=false;side=0;modes();},()->{myCats=true;side=0;selection();},()->{shopBack="home";shopCategory=0;store();},()->{shopBack="home";shopCategory=5;store();},this::settings,()->{repaintTimer.stop();musicTimer.stop();sound.close();dispose();}};
        for(int i=0;i<names.length;i++){JButton b=i==0?primary(names[i],actions[i]):button(names[i],actions[i]);b.setHorizontalAlignment(SwingConstants.LEFT);p.add(b);}
        JButton cat=new JButton();cat.setToolTipText("Meow");cat.setContentAreaFilled(false);cat.setBorderPainted(false);cat.setFocusPainted(false);cat.getAccessibleContext().setAccessibleName("Selected cat voice");cat.addActionListener(e->sound.meow(player.cat));p.add(cat);setPage("home",p);
    }
    void chooseMode(int id){mode=id;difficulty=0;auto=false;side=0;myCats=false;selection();}
    void modes(){
        JPanel base=box(new BorderLayout(8,8));JPanel top=header("Select Game Mode",this::home);
        String[] options=new String[Game.MAPS.length+1];options[0]="Random";System.arraycopy(Game.MAPS,0,options,1,Game.MAPS.length);JComboBox<String> combo=new JComboBox<>(options);combo.setSelectedIndex(selectedArena+1);top.add(combo,BorderLayout.EAST);base.add(top,BorderLayout.NORTH);
        JPanel content=box(new GridLayout(2,1,8,8));content.setBorder(new EmptyBorder(0,18,18,18));
        JPanel banner=new JPanel(null){@Override protected void paintComponent(Graphics raw){super.paintComponent(raw);Graphics2D g=(Graphics2D)raw.create();g.scale(getWidth()/640.,getHeight()/115.);HomeArt.modeBanner(g,Math.max(0,selectedArena));g.dispose();}@Override public void doLayout(){getComponent(0).setBounds((int)(18*getWidth()/640.),(int)(80*getHeight()/115.),(int)(112*getWidth()/640.),Math.max(25,(int)(28*getHeight()/115.)));}};
        banner.add(primary("PLAY",()->chooseMode(4)));combo.addActionListener(e->{selectedArena=combo.getSelectedIndex()-1;banner.repaint();});content.add(banner);
        JPanel cards=box(new GridLayout(2,2,8,8));for(int i=0;i<4;i++){final int id=i;cards.add(button("<html><center><b>"+Game.MODES[i]+"</b><br>"+Game.MODE_INFO[i]+"</center></html>",()->chooseMode(id)));}content.add(cards);base.add(content,BorderLayout.CENTER);setPage("modes",base);
    }

    ImageIcon portrait(int cat) {
        BufferedImage image = new BufferedImage(120, 82, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        Art.oval(g, 60, 72, 34, 5, "#192a20");
        Art.cat(g, 57, 37, cat, 1.35, false, false, false, 0);
        g.dispose();
        return new ImageIcon(image);
    }

    void selection() {
        Choice f = side == 0 ? player : enemy;
        boolean bossPreview=side==1&&difficulty==3;
        boolean random = side == 1 && auto && !bossPreview;
        if (alreadyEquipped(f, 6, equipped(f, 6).getName())) {
            f.ults[0] = -1;
            f.ults[1] = -1;
        }
        JPanel base = box(new BorderLayout());
        base.add(header(myCats ? "My Cats" : side == 0 ? "Select Your Cat" : "Select Enemy Cat", ()->{
            if (side == 0) {if(myCats)home();else modes();} else {
                side = 0;
                selection();
            }
        }), BorderLayout.NORTH);
        JPanel body = box(new GridLayout(1, 2, 18, 0));
        body.setBorder(new EmptyBorder(0, 18, 12, 18));
        JPanel roster = box(new GridLayout(0, 2, 8, 8));
        if(bossPreview){JLabel boss= new JLabel("Evil Larry",portrait(9),SwingConstants.CENTER);boss.setForeground(cream);boss.setVerticalTextPosition(SwingConstants.BOTTOM);boss.setHorizontalTextPosition(SwingConstants.CENTER);roster.add(boss);}
        for (int i = 0; i < Game.names.length && !bossPreview; i++) {
            if (side == 0 && !shop.ownsCat(i)) continue;
            final int cat = i;
            JButton b = button(Game.names[i], ()->{
                f.cat = cat;
                f.name = Game.names[cat];
                auto = false;
                sound.meow(cat);
                selection();
            });
            b.setIcon(portrait(i));
            b.setHorizontalTextPosition(SwingConstants.CENTER);
            b.setVerticalTextPosition(SwingConstants.BOTTOM);
            b.setBorder(new LineBorder(i == f.cat && !random ? gold : Art.color("#465b43"), i == f.cat && !random ? 2 : 1));
            roster.add(b);
        }
        JScrollPane catScroll = new JScrollPane(roster);
        catScroll.setBorder(null);
        catScroll.getVerticalScrollBar().setUnitIncrement(22);
        body.add(catScroll);
        JPanel details = box(new BorderLayout(0, 5));
        JPanel top = box(new BorderLayout(8, 0));
        JLabel icon = new JLabel(random ? "?" : "", random ? null : portrait(bossPreview?9:(side==0&&shop.skin()>0?9+shop.skin():f.cat)), SwingConstants.CENTER);
        icon.setFont(new Font("SansSerif", Font.BOLD, 38));
        icon.setForeground(gold);
        top.add(icon, BorderLayout.WEST);
        JPanel profile = box(new GridLayout(0, 1, 0, 2));
        JTextField name = new JTextField(bossPreview?"Evil Larry":f.name);
        name.setEnabled(!random&&!bossPreview);
        name.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { f.name = name.getText(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { f.name = name.getText(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { f.name = name.getText(); }
        });
        profile.add(label("Cat name", 12));
        profile.add(name);
        profile.add(label(side==1&&difficulty==3?"Evil Larry: HP 4200 · MP 900":"HP " + Game.MAX_HP[f.cat] + "    MP " + Game.MAX_MP[f.cat], 12));
        top.add(profile, BorderLayout.CENTER);
        if (side == 1 && mode!=3) {
            JCheckBox check = new JCheckBox("Auto", auto);
            check.setBackground(green);
            check.setForeground(cream);
            check.addActionListener(e -> {
                auto = check.isSelected();
                selection();
            });
            top.add(check, BorderLayout.EAST);
        }
        details.add(top, BorderLayout.NORTH);
        JPanel loadout = box(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.BOTH;
        c.insets = new Insets(2, 0, 2, 0);
        add(loadout, c, label("Abilities  6 / 6", 13));
        JPanel skills = box(new GridLayout(2, 3, 5, 5));
        for (int j = 0; j < 6; j++) skills.add(bossPreview?bossSlot(j):slot(f,j,random));
        c.weighty = 2;
        add(loadout, c, skills);
        c.weighty = 0;
        add(loadout, c, label("Ultimates  2 / 2", 13));
        JPanel ults = box(new GridLayout(1, 2, 5, 5));
        for (int j = 6; j < 8; j++) ults.add(bossPreview?bossSlot(j):slot(f,j,random));
        c.weighty = 1;
        add(loadout, c, ults);
        c.weighty = 0;
        add(loadout, c, label("Passives  2 / 2", 13));
        c.weighty = 1;
        JPanel passives = box(new GridLayout(1, 2, 5, 5));
        int breed=bossPreview?9:f.cat;
        JLabel fixed=label("<html><center><b>"+safeText(random?"Random breed":Game.passiveNames[breed])+"</b><br><font size='2'>(1st passive) · Locked</font></center></html>",13);
        fixed.setHorizontalAlignment(SwingConstants.CENTER);fixed.setOpaque(true);fixed.setBackground(panel);fixed.setForeground(cream);fixed.setBorder(new LineBorder(Art.color("#65775d")));fixed.setToolTipText(Game.passiveInfo[breed]);
        passives.add(fixed);passives.add(bossPreview?bossSlot(8):slot(f,8,random));
        add(loadout, c, passives);
        details.add(loadout, BorderLayout.CENTER);
        JPanel bottom = box(new BorderLayout());
        if (side == 1 && mode!=3) {
            JComboBox<String> levels = new JComboBox<>(new String[]{"Kitten - Normal", "Mamma Cat - Pro", "Street Cat - Expert", "Evil Larry - Final Boss"});
            levels.setSelectedIndex(difficulty);
            levels.addActionListener(e -> {
                difficulty = levels.getSelectedIndex();
                SwingUtilities.invokeLater(this::selection);
            });
            bottom.add(levels);
        } else if(side==0) bottom.add(button("Meowtore", () -> {
            shopBack = "selection";
            store();
        }));
        details.add(bottom, BorderLayout.SOUTH);
        body.add(details);
        base.add(body, BorderLayout.CENTER);
        JPanel foot = box(new FlowLayout(FlowLayout.RIGHT));
        foot.add(primary(side == 0 ? "Continue" : "Start Battle", ()->{
            if (!random && !bossPreview) {
                Set<String> used = new HashSet<>();
                for (int j = 0; j < 6; j++) if (!used.add(Game.skillKey(equipped(f, j).getName()))) {
                    error(new IllegalArgumentException("Choose six different skills."));
                    return;
                }
                if (alreadyEquipped(f, 6, equipped(f, 6).getName())) {
                    error(new IllegalArgumentException("Choose two different ultimates."));
                    return;
                }
            }
            if (side == 0) {
                if(mode==1||mode==2||mode==4)start();else {side = 1;selection();}
            } else start();
        }));
        if (!myCats) base.add(foot, BorderLayout.SOUTH);
        setPage("selection", base);
    }

    JLabel bossSlot(int i){Ability a=i==8?new Ability(Game.FREE_PASSIVE,0,0,0,"#a4dc83"):Game.bossSkills()[i];JLabel l=label("<html><center>"+a.getName()+"<br>"+(i==8?"(2nd passive)":stats(a)) +"</center></html>",12);l.setHorizontalAlignment(SwingConstants.CENTER);l.setOpaque(true);l.setBackground(panel);return l;}
    String safeText(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    Ability equipped(Choice f, int slot) {
        if (slot < 6) {
            int id = f.skills[slot];
            return id >= 0 ? Shop.items[id] : new Ability(f.custom[slot], f.damage[slot], f.mana[slot], 0, "#e5d3a7");
        }
        if (slot < 8) {
            int id = f.ults[slot - 6];
            return id >= 0 ? Shop.items[id] : Game.ultimate(f.cat, side == 1 && difficulty == 3, slot - 6);
        }
        return f.passive >= 0 ? Shop.items[f.passive] : new Ability(Game.FREE_PASSIVE, 0, 0, 0, "#a4dc83");
    }

    JButton card(String title, String subtitle, Color accent, Runnable action) {
        JButton b = button("<html><center><b>" + safeText(title) + "</b><br><font size='2'>" + safeText(subtitle) + "</font></center></html>", action);
        b.setFont(new Font("SansSerif", Font.PLAIN, 12));
        b.setBorder(new CompoundBorder(new LineBorder(accent), new EmptyBorder(3, 3, 3, 3)));
        b.setMargin(new Insets(0, 0, 0, 0));
        b.setPreferredSize(new Dimension(100, 45));
        b.setMinimumSize(new Dimension(0, 32));
        return b;
    }

    String stats(Ability a) {
        return a.getDamage() + " DMG / " + a.getMana() + " MP";
    }

    JButton slot(Choice f, int index, boolean random) {
        Ability a = equipped(f, index);
        String title = random ? "Random" : a.getName();
        String sub = index == 8 ? "(2nd passive)" : random ? "Auto" : index < 6 ? a.getDamage() + " DMG / " + a.getMana() + " MP · CD" + a.getCooldown() : stats(a);
        JButton b = card(title, sub, index == 8 ? Art.color("#8bbd76") : index >= 6 ? gold : Art.color(a.getColor()), () -> picker(f, index));
        b.setName("slot" + index);
        b.setEnabled(!random);
        b.setToolTipText(index == 8 ? f.passive < 0 ? Game.FREE_PASSIVE_INFO : Shop.passiveInfo(f.passive) : a.getName() + " | " + stats(a) + (index < 6 ? " | Cooldown: " + a.getCooldown() + " round(s)" : " | Once per match"));
        return b;
    }

    boolean alreadyEquipped(Choice f, int slot, String name) {
        int start = slot < 6 ? 0 : slot < 8 ? 6 : 8;
        int end = slot < 6 ? 6 : slot < 8 ? 8 : 9;
        for (int j = start; j < end; j++) {
            if (j != slot && Game.skillKey(equipped(f, j).getName()).equals(Game.skillKey(name))) return true;
        }
        return false;
    }

    void picker(Choice f, int slot) {
        String title = slot < 6 ? "Choose Ability " + (slot + 1) : slot < 8 ? "Choose Ultimate " + (slot - 5) : "Choose Passive";
        JDialog dialog = new JDialog(this, title, true);
        JPanel content = box(new BorderLayout(0, 10));
        content.setBorder(new EmptyBorder(12, 12, 12, 12));
        content.add(label(title, 19), BorderLayout.NORTH);
        JPanel grid = box(new GridLayout(0, slot < 6 ? 4 : 2, 6, 6));
        for (int i = 0; i < Shop.items.length; i++) {
            if (slot < 6 ? !Shop.isSkill(i) : slot < 8 ? !Shop.isUltimate(i) : i < Shop.ULT_END) continue;
            if (side == 0 && !shop.owns(i)) continue;
            final int id = i;
            Ability a = Shop.items[i];
            boolean used = alreadyEquipped(f, slot, a.getName());
            JButton b = card(a.getName(), used ? "Equipped" : slot == 8 ? "Passive" : slot < 6 ? a.getDamage() + " DMG / " + a.getMana() + " MP · CD" + a.getCooldown() : stats(a), Art.color(a.getColor()), () -> {
                if (slot < 6) f.skills[slot] = id;
                else if (slot < 8) f.ults[slot - 6] = id;
                else f.passive = id;
                dialog.dispose();
                selection();
            });
            b.setName("pick" + id);
            b.setEnabled(!used);
            b.setToolTipText(slot == 8 ? Shop.passiveInfo(id) : stats(a) + (slot < 6 ? " | Cooldown: " + a.getCooldown() + " round(s)" : " | Once per match"));
            grid.add(b);
        }
        if (slot < 6) grid.add(card("Custom Ability", "Name / damage / mana", gold, () -> {
            if (customSkill(f, slot, dialog)) {
                dialog.dispose();
                selection();
            }
        }));
        else {
            String name = slot == 8 ? Game.FREE_PASSIVE : Game.ultimate(f.cat, side == 1 && difficulty == 3, slot - 6).getName();
            JButton b = card(name, slot == 8 ? "Free passive" : "Signature", gold, () -> {
                if (slot == 8) f.passive = -1; else f.ults[slot - 6] = -1;
                dialog.dispose();
                selection();
            });
            if (slot == 8) b.setToolTipText(Game.FREE_PASSIVE_INFO);
            b.setEnabled(!alreadyEquipped(f, slot, name));
            grid.add(b);
        }
        content.add(grid, BorderLayout.CENTER);
        content.add(button("Back", dialog::dispose), BorderLayout.SOUTH);
        dialog.setContentPane(content);
        int rows = (grid.getComponentCount() + (slot < 6 ? 3 : 1)) / (slot < 6 ? 4 : 2);
        dialog.setSize(Math.min(getWidth() - 30, slot < 6 ? 660 : 430), 112 + rows * 58);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    boolean customSkill(Choice f, int slot, Component parent) {
        JPanel fields = box(new GridLayout(3, 2, 6, 6));
        JTextField name = new JTextField(f.custom[slot]);
        JSpinner damage = new JSpinner(new SpinnerNumberModel(f.damage[slot], 1, 2000, 1));
        JSpinner mana = new JSpinner(new SpinnerNumberModel(f.mana[slot], 1, 500, 1));
        fields.add(label("Skill name", 13)); fields.add(name);
        fields.add(label("Damage", 13)); fields.add(damage);
        fields.add(label("Mana cost", 13)); fields.add(mana);
        if (JOptionPane.showConfirmDialog(parent, fields, "Custom Ability", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return false;
        try {
            damage.commitEdit(); mana.commitEdit();
        } catch (java.text.ParseException ex) {
            error(new IllegalArgumentException("Enter valid damage and mana values."));
            return false;
        }
        String custom = name.getText().strip();
        if (custom.isEmpty()) custom = "Custom Paw";
        if (custom.length() > 24) custom = custom.substring(0, 24);
        if (Game.reservedSkillName(custom) || alreadyEquipped(f, slot, custom)) {
            error(new IllegalArgumentException("Choose a different regular skill name."));
            return false;
        }
        f.custom[slot] = custom;
        f.damage[slot] = (Integer)damage.getValue();
        f.mana[slot] = (Integer)mana.getValue();
        f.skills[slot] = -1;
        return true;
    }

    void add(JPanel p, GridBagConstraints c, Component a) {
        p.add(a, c);
        c.gridy++;
    }
    int shopCategory = 0;

    void store() {
        JPanel p = box(new BorderLayout());
        JPanel top = box(new BorderLayout());
        top.add(header("Meowtore", ()->{
            if (shopBack.equals("selection")) selection(); else home();
        }), BorderLayout.NORTH);
        JPanel tabs = box(new GridLayout(1, 6, 6, 0));
        String[] categories = {"Skills", "Ultimates", "Passives", "Cats", "Skins", "Rewards"};
        for (int j = 0; j < categories.length; j++) {
            int k = j;
            tabs.add((j == shopCategory ? primary(categories[j], ()->{
                shopCategory = k;
                store();
            }) : button(categories[j], ()->{
                shopCategory = k;
                store();
            })));
        }
        top.add(tabs, BorderLayout.SOUTH);
        p.add(top, BorderLayout.NORTH);
        JPanel items = box(new GridLayout(0, 3, 12, 12));
        items.setBorder(new EmptyBorder(10, 18, 18, 18));
        if (shopCategory == 4) {
            for(int i=0;i<Shop.SKINS.length;i++){
                final int id=i; JPanel card=box(new BorderLayout(5,5));card.setBackground(panel);card.setBorder(new EmptyBorder(10,10,10,10));card.setPreferredSize(new Dimension(240,165));
                card.add(label(Shop.SKINS[i],18),BorderLayout.NORTH);card.add(new JLabel(portrait(i==0?0:9+i),SwingConstants.CENTER),BorderLayout.CENTER);
                JButton b=primary(shop.skin()==i?"Equipped":shop.ownsSkin(i)?"Equip":i==4?"7-day reward":"Buy - "+Shop.SKIN_PRICES[i],()->{try{if(!shop.ownsSkin(id))shop.buySkin(id);shop.equipSkin(id);store();}catch(Exception ex){error(ex);}});b.setEnabled(shop.skin()!=i&&(i!=4||shop.ownsSkin(i)));card.add(b,BorderLayout.SOUTH);items.add(card);
            }
        } else if(shopCategory==5){
            JPanel card=box(new GridLayout(0,1,5,5));card.setBackground(panel);card.setBorder(new EmptyBorder(15,15,15,15));card.add(label("Win streak: "+shop.streak(),17));card.add(label("Every 3 wins: +150 / every 5 wins: +300",13));card.add(label("Play days: "+shop.days()+" / 7",16));card.add(label("Dragon skin at 7 days",14));card.add(label("Days need not be consecutive.",12));items.add(card);
        } else if (shopCategory == 3) {
            for (int i = 0; i < Game.names.length; i++) {
                final int id = i;
                JPanel card = box(new BorderLayout(5, 5));
                card.setBackground(panel);
                card.setBorder(new EmptyBorder(10, 10, 10, 10));
                card.setPreferredSize(new Dimension(240, 165));
                card.add(label(Game.names[i], 18), BorderLayout.NORTH);
                card.add(new JLabel(portrait(i), SwingConstants.CENTER), BorderLayout.CENTER);
                JButton buy = primary(shop.ownsCat(i) ? "Owned" : "Buy - " + Shop.catPrices[i], () -> {
                    try {
                        shop.buyCat(id);
                        sound.coin();
                        sound.meow(id);
                        store();
                    } catch (Exception ex) {
                        error(ex);
                    }
                });
                buy.setEnabled(!shop.ownsCat(i));
                card.add(buy, BorderLayout.SOUTH);
                items.add(card);
            }
        } else for (int i = 0; i < Shop.items.length; i++) {
            if (!Shop.category(i).equals(categories[shopCategory])) continue;
            int id = i;
            Ability a = Shop.items[i];
            JPanel card = box(new GridLayout(0, 1, 5, 5));
            card.setBackground(panel);
            card.setPreferredSize(new Dimension(240, 145));
            card.setBorder(new EmptyBorder(12, 12, 12, 12));
            JLabel title = label(a.getName(), 19);
            title.setForeground(Art.color(a.getColor()));
            card.add(title);
            if (i < Shop.ULT_END) {
                card.add(label(a.getDamage() + " DMG", 14));
                card.add(label(a.getMana() + " MP" + (Shop.isSkill(i) ? " | CD " + a.getCooldown() + " rounds" : " | Once per match"), 14));
            } else card.add(label("<html>" + Shop.passiveInfo(i) + "</html>", 12));
            // ayaw ko na po sirrrr
            JButton b = primary(shop.owns(i) ? "Owned" : "Buy - " + a.getPrice(), ()->{
                try {
                    data = game.handle(args("action", "buy", "id", "" + id));
                    sound.coin();
                    store();
                } catch (Exception ex) {
                    error(ex);
                }
            });
            b.setEnabled(!shop.owns(i));
            card.add(b);
            items.add(card);
        }
        JScrollPane scroll = new JScrollPane(items);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(22);
        p.add(scroll, BorderLayout.CENTER);
        setPage("shop", p);
    }

    void settings() {
        JPanel p = box(new BorderLayout());
        p.add(header("Settings", this::home), BorderLayout.NORTH);
        JPanel body = box(new GridLayout(0, 1, 8, 8));
        body.setBorder(new EmptyBorder(30, 90, 30, 90));
        String[] names = {"Master", "Music", "Sound effects", "Cat voices"};
        int[] values = {sound.master, sound.music, sound.effects, sound.voice};
        for (int i = 0; i < 4; i++) {
            int id = i;
            body.add(label(names[i], 17));
            JSlider s = new JSlider(0, 100, values[i]);
            s.setBackground(green);
            s.setForeground(cream);
            s.setMajorTickSpacing(25);
            s.setPaintLabels(true);
            s.addChangeListener((e)->{
                switch (id) {
                case 0 -> sound.master = s.getValue();
                case 1 -> sound.music = s.getValue();
                case 2 -> sound.effects = s.getValue();
                case 3 -> sound.voice = s.getValue();
                }
            });
            body.add(s);
        }
        p.add(body);
        JPanel cheat = box(new BorderLayout(12, 0));
        cheat.setBorder(new EmptyBorder(8, 90, 20, 90));
        cheat.add(label("Cheat: Add money +5,000", 16), BorderLayout.CENTER);
        cheat.add(primary("Confirm", this::confirmMoney), BorderLayout.EAST);
        p.add(cheat, BorderLayout.SOUTH);
        setPage("settings", p);
    }

    void confirmMoney() {
        JRootPane root = getRootPane();
        Component old = root.getGlassPane();
        JPanel overlay = new JPanel(new GridBagLayout()) {
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(12, 22, 16, 120));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        overlay.setOpaque(false);
        overlay.addMouseListener(new java.awt.event.MouseAdapter() {});
        JPanel holder = box(new BorderLayout(0, 16));
        holder.setBackground(panel);
        holder.setBorder(new CompoundBorder(new LineBorder(gold), new EmptyBorder(22, 24, 22, 24)));
        holder.add(label("Add 5,000 Meowcoins?", 16), BorderLayout.CENTER);
        Runnable close = () -> { overlay.setVisible(false); root.setGlassPane(old); };
        JPanel buttons = box(new GridLayout(1, 2, 8, 0));
        buttons.add(button("Cancel", close));
        buttons.add(primary("Confirm", () -> {
            close.run();
            data = game.handle(args("action", "cheat"));
            sound.coin();
            error(new IllegalArgumentException("5,000 Meowcoins added."));
        }));
        holder.add(buttons, BorderLayout.SOUTH);
        overlay.add(holder);
        root.setGlassPane(overlay);
        overlay.setVisible(true);
        buttons.getComponent(0).requestFocusInWindow();
    }

    void fields(Map<String, String> m, Choice f, String prefix) {
        m.put(prefix + "cat", "" + f.cat);
        m.put(prefix + "name", f.name);
        m.put(prefix + "passiveId", "" + f.passive);
        for (int j = 0; j < 2; j++) m.put(prefix + "ult" + (j + 1), "" + f.ults[j]);
        for (int j = 0; j < 6; j++) {
            String key = prefix + (j + 1);
            m.put(key, "" + f.skills[j]);
            m.put(key + "name", f.custom[j]);
            m.put(key + "damage", "" + f.damage[j]);
            m.put(key + "mana", "" + f.mana[j]);
        }
    }

    void start() {
        Map<String, String> m = args("action", "start", "difficulty", "" + difficulty, "auto", "" + auto,"mode",""+mode,"arena",""+selectedArena);
        fields(m, player, "p");
        fields(m, enemy, "e");
        try {
            if(mode==4){FieldBattle field=new FieldBattle(game.battlefieldPlayer(m),shop,selectedArena,new Random());setPage("field",new FieldView(field,sound,this::modes,this::start));return;}
            data = game.handle(m);
            openBattle();
        } catch (Exception ex) {
            error(ex);
        }
    }

    void openBattle() {
        difficulty=num(data,"difficulty");
        shown = data;
        fx = null;
        busy = false;
        skillMenu = false;
        ultimateMenu = false;
        chatOpen = false;
        message = "What will " + text(map(data.get(num(data,"turn")==1?"enemy":"player")), "name") + " do?";
        battle = new Battle();
        setPage("battle", battle);
        battle.refresh();
        sound.meow(num(map(data.get("enemy")), "type"));
    }

    void later(int ms, Runnable r) {
        int id = scene;
        javax.swing.Timer t = new javax.swing.Timer(ms, (e)->{
            if (id == scene) r.run();
        });
        t.setRepeats(false);
        t.start();
    }

    void move(int n) {
        if (busy) return;
        try {
            Map<String, Object> old = shown;
            data = game.handle(args("action", "move", "move", "" + n));
            animate(old, true);
        } catch (Exception ex) {
            message = ex.getMessage();
            battle.refresh();
        }
    }

    void animate(Map<String, Object> old, boolean follow) {
        fx = map(data.get("event"));
        busy = true;
        fxStart = System.currentTimeMillis();
        boolean ult = yes(fx, "ultimate");
        boolean revived = yes(fx, "revived");
        boolean missed = yes(fx, "missed");
        boolean bonusMiss = yes(fx, "bonusMissed");
        boolean doubleSkill = yes(fx, "doubleSkill");
        int side = num(fx, "side");
        int damage = num(fx, "damage");
        int bonus = fx.get("bonusDamage") instanceof Number ? num(fx, "bonusDamage") : 0;
        int first = damage - bonus;
        int extraTime = (bonus > 0 || bonusMiss) ? 850 : 0;
        String who = text(map(data.get(side == 0 ? "player" : "enemy")), "name");
        String target = text(map(data.get(side == 0 ? "enemy" : "player")), "name");
        message = ult ? text(fx, "combo") + " = " + text(fx, "name") + "!" : who + " used " + text(fx, "name") + "!";
        sound.meow(num(map(data.get(side == 0 ? "player" : "enemy")), "type"), ult ? 2 : 1);
        if (ult) {
            sound.setRock(true);
            sound.ultimate();
            List<?> pair = (List<?>)fx.get("comboSkills");
            if (pair.size() == 2) {
                sound.element(num(map(pair.get(0)), "element"));
                later(230, () -> sound.element(num(map(pair.get(1)), "element")));
            }
            if (text(fx, "name").equals("Meteor Meow")) later(350, () -> sound.element(7));
            if (text(fx, "name").equals("Inferno Paws")) later(550, () -> sound.element(8));
        }
        battle.refresh();
        int impact = ult ? 1050 : 300;
        later(impact, ()->{
            shown = data;
            if (bonus > 0) {
                shown = new HashMap<>(data);
                String key = side == 0 ? "enemy" : "player";
                Map<String, Object> firstHit = new HashMap<>(map(data.get(key)));
                firstHit.put("hp", Math.max(0, num(map(old.get(key)), "hp") - first));
                shown.put(key, firstHit);
                shown.put("speech", text(old, "speech"));
                shown.put("chat", old.get("chat"));
            } else if (revived) {
                shown = new HashMap<>(data);
                String key = side == 0 ? "enemy" : "player";
                Map<String, Object> knocked = new HashMap<>(map(data.get(key)));
                knocked.put("hp", 0);
                shown.put(key, knocked);
                shown.put("speech", text(old, "speech"));
            }
            if (damage > 0 || missed) {
                if (yes(fx,"firstMissed")) sound.element(7); else sound.impact(num(fx,"element"),ult);
                if (first > 0) sound.meow(num(map(data.get(side == 0 ? "enemy" : "player")), "type"), 3);
            } else sound.coin();
            if (missed && damage == 0) message = who + " used " + text(fx, "name") + "! It missed.";
            else message = damage > 0 ? who + " used " + text(fx, "name") + "! " + first + " damage." : who + " recovered mana.";
            battle.refresh();
        });
        if (bonus > 0 || bonusMiss) later(impact + extraTime, () -> {
            shown = data;
            if (revived) {
                shown = new HashMap<>(data);
                String key = side == 0 ? "enemy" : "player";
                Map<String, Object> knocked = new HashMap<>(map(data.get(key)));
                knocked.put("hp", 0);
                shown.put(key, knocked);
            }
            if (bonusMiss) sound.element(7); else sound.impact(num(fx,"element"),false);
            if (!bonusMiss) sound.meow(num(map(data.get(side == 0 ? "enemy" : "player")), "type"), 3);
            message = bonusMiss ? "Double skill! " + text(fx, "name") + " repeated, but missed." : "Double skill! " + text(fx, "name") + " repeats for " + bonus + " damage.";
            battle.refresh();
        });
        if (revived) later(impact + extraTime + 850, ()->{
            shown = data;
            sound.phoenix();
            message = target + " activated Phoenix! Restored " + Shop.REVIVE_HP + " HP.";
            battle.refresh();
        });
        later(impact + extraTime + (revived ? 4800 : 3000), ()->{
            if (!text(data, "result").isEmpty()) {
                busy = false;
                result();
            } else if (follow && num(data,"mode")!=3) enemyTurn(); else {
                busy = false;
                skillMenu = false;
                ultimateMenu = false;
                message = "What will " + text(map(data.get(num(data,"turn")==1?"enemy":"player")), "name") + " do?";
                battle.refresh();
            }
        });
    }

    void enemyTurn() {
        data = game.handle(args("action", "taunt"));
        shown = data;
        message = text(map(data.get("enemy")), "name") + "\'s turn...";
        battle.refresh();
        later(2200, this::enemyAttack);
    }

    void enemyAttack() {
        Map<String, Object> old = shown;
        data = game.handle(args("action", "enemy"));
        animate(old, false);
    }

    void result() {
        sound.setRock(false);
        sound.meow(num(map(data.get("player")), "type"), text(data, "result").equals("win") ? 4 : 3);
        if (text(data, "result").equals("win")) sound.win(); else sound.lose();
        message = "Battle finished.";
        battle.refresh();
    }

    JTextArea words(int size) {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setForeground(cream);
        a.setFont(new Font("SansSerif", Font.PLAIN, size));
        return a;
    }

    class Battle extends JPanel {
        final JTextArea speech = words(13);
        final JTextArea dialog = words(15);
        final JPanel actions = box(new GridLayout(0, 3, 3, 3));
        final JPanel chat = box(new BorderLayout(4, 4));
        final JPanel results = box(new GridLayout(0, 1, 5, 5));
        final JButton chatButton = button("", ()->{
            chatOpen = !chatOpen;
            refresh();
        });
        final JTextArea log = new JTextArea();
        final BufferedImage frame = new BufferedImage(640, 360, BufferedImage.TYPE_INT_RGB);
        int written = 0;
        int seen = 0;

        Battle() {
            setLayout(null);
            setBackground(green);
            speech.setOpaque(true);
            speech.setBackground(panel);
            speech.setBorder(new EmptyBorder(5, 8, 5, 8));
            dialog.setOpaque(true);
            dialog.setBackground(panel);
            dialog.setBorder(new EmptyBorder(7, 10, 7, 10));
            add(speech);
            add(dialog);
            add(actions);
            chatButton.setToolTipText("Battle Chat");
            chatButton.setBorder(new LineBorder(gold));
            add(chatButton);
            chat.setBorder(new LineBorder(Art.color("#8d9d80")));
            JPanel top = box(new BorderLayout());
            top.add(label("Battle Chat", 15));
            top.add(button("X", ()->{
                chatOpen = false;
                refresh();
            }), BorderLayout.EAST);
            chat.add(top, BorderLayout.NORTH);
            log.setEditable(false);
            log.setLineWrap(true);
            log.setWrapStyleWord(true);
            log.setBackground(Art.color("#1c2c23"));
            log.setForeground(cream);
            log.setFont(new Font("SansSerif", Font.PLAIN, 13));
            chat.add(new JScrollPane(log));
            add(chat);
            setComponentZOrder(chat, 0);
            results.setBorder(new CompoundBorder(new LineBorder(gold), new EmptyBorder(10, 15, 10, 15)));
            add(results);
            setComponentZOrder(results, 1);
        }

        void place(Component c, int x, int y, int w, int h) {
            c.setBounds(x * getWidth() / 640, y * getHeight() / 360, w * getWidth() / 640, h * getHeight() / 360);
        }

        @Override
        public void doLayout() {
            place(speech, 402, 72, 220, 43);
            place(dialog, 18, 300, 300, 48);
            place(actions, 322, skillMenu ? 246 : 300, 300, skillMenu ? 102 : 48);
            place(chatButton, 8, 165, 37, 30);
            place(chat, 48, 76, 235, 212);
            place(results, 215, 85, 210, 225);
        }

        void refresh() {
            Map<String, Object> p = map(shown.get("player"));
            Map<String, Object> e = map(shown.get("enemy"));
            speech.setText((num(shown,"mode")==3?"Player "+(Math.min(1,num(shown,"turn"))+1)+" turn":text(e,"name")) + "\n" + text(shown, "speech"));
            dialog.setText((num(shown,"mode")==1||num(shown,"mode")==2?"Wave "+num(shown,"stage")+" · ":num(shown,"mode")==3?"Player "+(Math.min(1,num(shown,"turn"))+1)+" · ":"")+message);
            List<?> entries = (List<?>)shown.get("chat");
            if (entries.size() < written) {
                log.setText("");
                written = 0;
            }
            if (entries.size() > written) {
                StringBuilder b = new StringBuilder();
                for (int i = written; i < entries.size(); i++) {
                    Map<String, Object> m = map(entries.get(i));
                    b.append("R").append(m.get("round")).append(" | ").append(m.get("who")).append(": ").append(m.get("text")).append("\n\n");
                }
                log.append(b.toString());
                written = entries.size();
                if (chatOpen) log.setCaretPosition(log.getDocument().getLength());
            }
            if (chatOpen) seen = entries.size();
            chatButton.setIcon(new Icon(){

                public int getIconWidth() {
                    return 22;
                }

                public int getIconHeight() {
                    return 22;
                }

                public void paintIcon(Component c, Graphics raw, int x, int y) {
                    Graphics2D g = (Graphics2D)raw.create();
                    g.translate(x, y);
                    g.setColor(gold);
                    g.drawRect(2, 2, 17, 13);
                    g.drawLine(5, 15, 5, 20);
                    g.drawLine(5, 20, 11, 15);
                    g.drawLine(6, 6, 15, 6);
                    g.drawLine(6, 10, 13, 10);
                    if (entries.size() > seen) {
                        g.setColor(Color.YELLOW);
                        g.fillOval(16, 0, 6, 6);
                    }
                    g.dispose();
                }
            });
            chat.setVisible(chatOpen);
            boolean end = !busy && !text(data, "result").isEmpty();
            results.setVisible(end);
            actions.setVisible(!end);
            dialog.setVisible(!end);
            speech.setVisible(!end);
            actions.removeAll();
            actions.setLayout(new GridLayout(0, skillMenu && !ultimateMenu ? 3 : 2, 3, 3));
            results.removeAll();
            if (end) {
                String r = text(data, "result");
                JLabel title = label(num(data,"mode")==3&&!r.equals("run")?(r.equals("win")?"PLAYER 1 WINS":"PLAYER 2 WINS"):r.equals("win") ? (yes(data,"canAdvance")?"WAVE CLEARED":"VICTORY") : r.equals("lose") ? "DEFEAT" : "RETREAT", 24);
                title.setForeground(gold);
                results.add(title);
                results.add(label("Rounds: " + data.get("round"), 14));
                results.add(label("Damage dealt: " + data.get("damageDealt"), 14));
                results.add(label("Damage received: " + data.get("damageReceived"), 14));
                results.add(label("Remaining HP: " + p.get("hp"), 14));
                results.add(primary(yes(data,"canAdvance")?"Next Battle":num(data,"mode")==3?"Rematch":r.equals("win") ? "Continue" : "Try Again", ()->{
                    if(yes(data,"canAdvance")){data=game.handle(args("action","next"));openBattle();}else if (r.equals("win")&&num(data,"mode")!=3) home(); else {
                        data = game.handle(args("action", "rematch"));
                        openBattle();
                    }
                }));
                results.add(button("Main Menu", Window.this::home));
            } else if (skillMenu) {
                Map<String,Object> actor=num(data,"mode")==3&&num(data,"turn")==1?e:p;
                List<?> skills = (List<?>)actor.get("skills");
                for (int i = ultimateMenu ? 6 : 0; i < (ultimateMenu ? 8 : 6); i++) {
                    final int n = i;
                    Map<String, Object> a = map(skills.get(i));
                    int cd = num(a, "remainingCooldown");
                    boolean spent = i >= 6 && (num(actor, "usedUlts") & (1 << (i - 6))) != 0;
                    String caption = cd > 0 ? "CD " + cd : spent ? "Used" : i >= 6 && !yes(actor, "activated") ? "Combo locked" : "";
                    JButton button = button(caption.isEmpty() ? text(a, "name") : "<html><center><font color='#aebda5'>" + safeText(text(a, "name")) + "<br>" + caption + "</font></center></html>", ()->Window.this.move(n));
                    button.setFont(new Font("SansSerif", Font.BOLD, 11));
                    button.setMargin(new Insets(1, 1, 1, 1));
                    button.setBorder(new LineBorder(Art.color("#788b70")));
                    if (i >= 6) {
                        button.setBackground(Art.color("#745061"));
                        button.setForeground(cream);
                    }
                    button.setToolTipText(text(a, "name") + " | " + a.get("damage") + " DMG / " + a.get("mana") + " MP" + (i < 6 ? " | Cooldown: " + a.get("cooldown") + " round(s)" : " | Once per match"));
                    button.setEnabled(!busy && num(actor, "mana") >= num(a, "mana") && (i < 6 ? cd == 0 : yes(actor, "activated") && !spent));
                    actions.add(button);
                }
                if (!ultimateMenu) {
                    JButton recover = button("Recover", ()->Window.this.move(Cat.RECOVER));
                    recover.setEnabled(!busy);
                    actions.add(recover);
                    JButton ults = button("Ultimates", () -> {
                        ultimateMenu = true;
                        message = yes(actor, "activated") ? "Combo: " + text(actor, "combo") : "Use two different skills to unlock ultimates.";
                        refresh();
                    });
                    ults.setEnabled(!busy);
                    actions.add(ults);
                }
                JButton back = button("Back", ()->{
                    if (ultimateMenu) { ultimateMenu = false; message = "Choose an ability."; }
                    else skillMenu = false;
                    refresh();
                });
                back.setEnabled(!busy);
                actions.add(back);
            } else {
                JButton fight = primary("Fight", ()->{
                    skillMenu = true;
                    ultimateMenu = false;
                    message = "Choose an ability.";
                    refresh();
                });
                JButton run = button("Run", ()->{
                    data = game.handle(args("action", "run"));
                    shown = data;
                    result();
                });
                for (JButton a : new JButton[]{fight, run}) {
                    a.setEnabled(!busy);
                    actions.add(a);
                }
            }
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics raw) {
            Graphics2D g = frame.createGraphics();
            long t = System.currentTimeMillis();
            Art.arena(g,t,num(shown,"arena"));
            Map<String, Object> p = map(shown.get("player"));
            Map<String, Object> e = map(shown.get("enemy"));
            boolean moonNight = yes(p, "nightActive") || yes(e, "nightActive");
            long dt = t - fxStart;
            boolean ult = fx != null && yes(fx, "ultimate");
            int impact = ult ? 1050 : 300;
            int s = fx == null ? 0 : num(fx, "side");
            boolean dark = ult && dt < 1200;
            if (dark) {
                float a = (float)(Math.min(1, dt / 280.0) * Math.max(0, Math.min(1, (1200 - dt) / 350.0)));
                g.setColor(new Color(32, 21, 44, (int)(a * 200)));
                g.fillRect(0, 0, 640, 360);
                Art.eyes(g, a * 0.85F, text(fx, "color"), s == 0 ? num(p, "type") : num(e, "type"), s == 1 && difficulty == 3);
                Art.ultimateAura(g, Art.ultimateType(text(fx, "name")), dt, text(fx, "color"));
                g.setColor(cream);
                g.setFont(new Font("SansSerif", Font.BOLD, 15));
                String title = text(fx, "name");
                g.drawString(title, 320 - g.getFontMetrics().stringWidth(title) / 2, 96);
            }
            if (moonNight) {
                g.setColor(new Color(16, 24, 44, 92));
                g.fillRect(0, 0, 640, 360);
                int mx = 525;
                int my = 72;
                g.setColor(new Color(255, 245, 210, 52));
                g.fillOval(mx - 34, my - 34, 68, 68);
                g.setColor(new Color(255, 244, 210, 220));
                g.fillOval(mx - 22, my - 22, 44, 44);
                g.setColor(new Color(205, 218, 255, 28));
                for (int i = 0; i < 18; i++) {
                    int sx = (i * 37 + 19) % 620 + 10;
                    int sy = (i * 59 + 31) % 120 + 8;
                    g.fillRect(sx, sy, 2, 2);
                }
            }
            double bob = Math.sin(t / 900.0) * 3;
            double other = Math.sin(t / 900.0 + 1.8) * 3;
            int bonus = fx != null && fx.get("bonusDamage") instanceof Number ? num(fx, "bonusDamage") : 0;
            int extraTime = fx!=null&&yes(fx,"doubleSkill") ? 850 : 0;
            boolean revive = fx != null && yes(fx, "revived") && dt >= impact + extraTime + 850 && dt < impact + extraTime + 3250;
            double reviveTime = dt - impact - extraTime - 850;
            if (revive) Art.phoenix(g, s == 0 ? 475 : 165, reviveTime);
            Art.island(g, 165, 236 + bob);
            Art.island(g, 475, 222 + other);
            double lunge = fx != null && dt < impact ? Math.sin(Math.PI * dt / impact) * 17 : 0;
            boolean end = !busy && !text(data, "result").isEmpty();
            boolean win = end && text(data, "result").equals("win");
            boolean lose = end && text(data, "result").equals("lose");
            double jump = Math.abs(Math.sin(t / 180.0)) * 8;
            Art.cat(g, 165 + (s == 0 ? lunge : 0), 166 + bob - (win ? jump : 0), num(p,"skin")>0?9+num(p,"skin"):num(p,"type"), 2.45, false, num(p, "hp") == 0, false, t);
            Art.cat(g, 475 - (s == 1 ? lunge : 0), 152 + other - (lose ? jump : 0), num(e, "type"), 2.45, true, num(e, "hp") == 0, difficulty == 3, t);
            if (ult && dt < 550 && fx.get("comboSkills") instanceof List<?> pair && pair.size() == 2) {
                double q = Math.min(1, dt / 550.0);
                double cx = s == 0 ? 165 : 475, cy = (s == 0 ? 166 + bob : 152 + other) - 18;
                for (int i = 0; i < 2; i++) {
                    double x = cx + (i == 0 ? -1 : 1) * (70 * (1 - q));
                    double y = cy - 14 - 24 * Math.sin(q * Math.PI);
                    Art.oval(g, x, y, 10 + 5 * q, 10 + 5 * q, text(map(pair.get(i)), "color"));
                    Art.oval(g, x, y, 4, 4, "#fff1da");
                }
                g.setFont(new Font("SansSerif", Font.BOLD, 11));
                g.setColor(cream);
                String combo = text(fx, "combo");
                g.drawString(combo, 320 - g.getFontMetrics().stringWidth(combo) / 2, 112);
            }
            if (ult && text(fx, "name").equals("Meteor Meow") && dt >= 350 && dt < impact) {
                Art.meteor(g, s == 0 ? 475 : 165, s == 0 ? 152 + other : 166 + bob, (dt - 350) / (double) (impact - 350), s);
            }
            if (ult && text(fx, "name").equals("Inferno Paws") && dt >= 550 && dt < impact) {
                Art.lava(g, s == 0 ? 475 : 165, (s == 0 ? 152 + other : 166 + bob) + 54, (dt - 550) / (double)(impact - 550) * .25);
            }
            if (fx != null && dt >= impact && dt < impact + 850 + extraTime && (num(fx, "damage") > 0 || yes(fx, "missed"))) {
                boolean repeat = (bonus > 0 || yes(fx, "bonusMissed")) && dt >= impact + 850;
                double q = (dt - impact - (repeat ? 850 : 0)) / 850.0;
                double x = s == 0 ? 475 : 165, y = s == 0 ? 152 + other : 166 + bob;
                boolean miss = repeat ? yes(fx, "bonusMissed") : yes(fx, "firstMissed");
                int shownDamage = repeat ? bonus : num(fx, "damage") - bonus;
                if (!miss) {
                    Art.elementImpact(g, x, y, q, num(fx, "element"), text(fx, "color"), ult);
                    if(s==1&&difficulty==3&&(ult||text(fx,"name").equals("Dread Roar"))) Art.roarWave(g,x,y,q,s,ult);
                    if (ult) Art.ultimateImpact(g, x, y, q, Art.ultimateType(text(fx, "name")), text(fx, "color"));
                    Art.scratch(g, x, y, q, text(fx, "color"), ult, s, shownDamage);
                } else {
                    g.setColor(cream);
                    g.setFont(new Font("SansSerif", Font.BOLD, 20));
                    String missText = "MISS!";
                    g.drawString(missText, (int)x - g.getFontMetrics().stringWidth(missText) / 2, (int)y - 62);
                }
                if (repeat) {
                    g.setColor(gold); g.setFont(new Font("SansSerif", Font.BOLD, 13));
                    g.drawString("DOUBLE SKILL!", (int)x - 45, (int)y - 80);
                }
            }
            if (revive) Art.feather(g, s == 0 ? 475 : 165, (s == 0 ? 152 + other : 166 + bob) - 59, reviveTime);
            if (end) {
                g.setColor(new Color(20, 35, 28, 75));
                g.fillRect(0, 0, 640, 360);
                if (win) for (int j = 0; j < 25; j++) Art.rect(g, j * 97 % 620 + 10, (j * 47 + t / 20) % 300, 4, 4, "#f5e4b4");
            }
            hud(g, p, 18, false, dark||moonNight||num(shown,"arena")>=3);
            hud(g, e, 370, true, dark||moonNight||num(shown,"arena")>=3);
            g.setColor(dark||moonNight||num(shown,"arena")>=3 ? cream : green);
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            g.drawString("ROUND", 303, 23);
            g.setFont(new Font("SansSerif", Font.BOLD, 22));
            int rn = num(shown, "round");
            g.drawString((rn < 10 ? "0" : "") + rn, 306, 44);
            g.dispose();
            Graphics2D out = (Graphics2D)raw.create();
            out.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            out.drawImage(frame, 0, 0, getWidth(), getHeight(), null);
            out.dispose();
        }

        void hud(Graphics2D g, Map<String, Object> a, int x, boolean reverse, boolean dark) {
            g.setColor(dark ? cream : green);
            g.setFont(new Font("SansSerif", Font.BOLD, 12));
            String name = text(a, "name");
            g.drawString(name, reverse ? x + 252 - g.getFontMetrics().stringWidth(name) : x, 25);
            String h = "" + num(a, "hp");
            g.drawString(h, reverse ? x : x + 252 - g.getFontMetrics().stringWidth(h), 25);
            Art.rect(g, x, 31, 252, 14, "#e5d7af");
            Art.rect(g, x + 1, 32, 250, 12, "#26382b");
            double hp = num(a, "hp") / (double)num(a,"maxHp") * 250;
            Art.rect(g, reverse ? x + 251 - hp : x + 1, 32, hp, 12, num(a, "hp") <= 500 ? "#ce9a69" : "#91bd68");
            Art.rect(g, x, 49, 252, 6, "#30474c");
            double mp = num(a, "mana") / (double)num(a,"maxMana") * 252;
            Art.rect(g, reverse ? x + 252 - mp : x, 49, mp, 6, "#81b7db");
            g.setColor(dark ? cream : green);
            g.setFont(new Font("SansSerif", Font.BOLD, 9));
            String mana = num(a, "mana") + " MP";
            g.drawString(mana, reverse ? x + 252 - g.getFontMetrics().stringWidth(mana) : x, 65);
            String charge = yes(a, "activated") ? "COMBO READY" : "COMBO " + num(a, "charge") + "/2";
            g.drawString(charge, reverse ? x : x + 252 - g.getFontMetrics().stringWidth(charge), 65);
        }
    }
}
