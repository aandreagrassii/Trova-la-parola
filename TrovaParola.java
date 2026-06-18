
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.Random;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TrovaParola extends JFrame {

    private JButton[] pulsanteParole;
    private JButton pulsanteFeedBack;
    private boolean[] pulsantiSelected;
    private String linguaScelta;
    private int currentLine = 0;
    private String parolaTMP;
    private boolean clickati = false;
    private JPanel pannelloPULSANTI;
    private JLabel label;

    private static final Color COLORE_ROSSO = new Color(255, 36, 0);
    private static final Color COLORE_VERDE = new Color(119, 221, 119);
    private static final Color COLORE_GIALLO = new Color(255, 255, 102);

    public TrovaParola() {
        label = new JLabel("", SwingConstants.CENTER);
        label.setFont(new Font(label.getFont().getName(), Font.BOLD, 16));
        pulsanteParole = new JButton[25];
        pulsantiSelected = new boolean[25];

        JPanel pannelloMain = new JPanel(new BorderLayout());
         pannelloPULSANTI = new JPanel(new GridLayout(5, 5, 10, 10));
        JPanel pannelloGIOCO = new JPanel();

        scegliLingua();
        leggiContenutoDaFile();
        mischiaPulsanti();
        label.setText(getTestoLabel( parolaTMP));

        pulsanteFeedBack = new JButton();

        if (linguaScelta.equals("Italiano")) {
            pulsanteFeedBack.setText("Verifica");
            setTitle("Gioco delle Parole");
        } else if (linguaScelta.equals("Inglese")) {
            pulsanteFeedBack.setText("Check");
            setTitle("Word game");
        }

        pulsanteFeedBack.setBackground(Color.CYAN);

        pulsanteFeedBack.addActionListener(new NextListener(this));

        pannelloGIOCO.add(pulsanteFeedBack);


        pannelloMain.add(pannelloPULSANTI, BorderLayout.CENTER);
        pannelloMain.add(pannelloGIOCO, BorderLayout.SOUTH);
        pannelloMain.add(label, BorderLayout.NORTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setContentPane(pannelloMain);
        setSize(400, 400);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void leggiContenutoDaFile() {
        String[] contenuto = new String[25];

        try (BufferedReader br = new BufferedReader(new FileReader("parole_" + linguaScelta + ".txt"))) {
            String linea;
            int index = 0;

            while ((linea = br.readLine()) != null && index < 25) {
                contenuto[index++] = linea;
            }
 // Fino a 22 pulsanti diversi
            for (int i = 0; i < 22; i++) {
                pulsanteParole[i] = new JButton(contenuto[i]);
                pulsanteParole[i].setPreferredSize(new Dimension(50, 50));
                pulsanteParole[i].addActionListener(new ButtonClickListener(i));
                pannelloPULSANTI.add(pulsanteParole[i]);
            }

            Random rand = new Random();
            int randomIndex = rand.nextInt(index);

            for (int i = 22; i < 25; i++) { // Da 22 a 25 +1 pulsanti uguali
                pulsanteParole[i] = new JButton(contenuto[randomIndex]);
                pulsanteParole[i].setPreferredSize(new Dimension(50, 50));
                pulsanteParole[i].addActionListener(new ButtonClickListener(i));
                pannelloPULSANTI.add(pulsanteParole[i]);
            }

            parolaTMP = contenuto[randomIndex];

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private JButton createColoredButton(String label, Color color) {
        JButton button = new JButton(label);
        button.setBackground(color);
        return button;
    }

    private class ButtonClickListener implements ActionListener {
        private int buttonIndex;

        public ButtonClickListener(int index) {
            this.buttonIndex = index;
        }

        public void actionPerformed(ActionEvent e) {
            Color selezioneCol = new Color(220, 220, 220);
            pulsantiSelected[buttonIndex] = !pulsantiSelected[buttonIndex];

            if (!clickati) {
                for (int i = 0; i < 25; i++) {
                    if (pulsantiSelected[i]) {
                        pulsanteParole[i].setBackground(selezioneCol);
                    } else {
                        if (!pulsanteParole[i].isEnabled()) {
                            pulsanteParole[i].setBackground(selezioneCol);
                        } else {
                            pulsanteParole[i].setBackground(null);
                        }
                    }
                }
            }
        }
    }

    private class NextListener implements ActionListener {
        private TrovaParola c;

        public NextListener(TrovaParola c) {
            this.c = c;
        }

        public void actionPerformed(ActionEvent e) {
            int selezione = 0;
            int giuste = 0;
            int sbagliate = 0;
            int mancate = 0;
            if ("Italiano".equals(linguaScelta)) {
                if ("Verifica".equals(pulsanteFeedBack.getText())) {
                    pulsanteFeedBack.setText("Ricomincia");
                    clickati = true;

                    for (int i = 0; i < 25; i++) {
                        if (pulsantiSelected[i]) {
                            String testoPulsante = pulsanteParole[i].getText();
                            if (parolaTMP.equals(testoPulsante)) {
                                pulsanteParole[i].setBackground(COLORE_VERDE);
                                selezione++;
                                giuste++;
                            } else {
                                pulsanteParole[i].setBackground(COLORE_ROSSO);
                                selezione++;
                                sbagliate++;
                            }
                        } else {
                            String testoPulsante = pulsanteParole[i].getText();
                            if (parolaTMP.equals(testoPulsante)) {
                                pulsanteParole[i].setBackground(COLORE_GIALLO);
                                mancate++;
                            } else {
                                pulsanteParole[i].setBackground(null);
                            }
                        }
                    }
                    mostraAnnuncioFinale(selezione, giuste, sbagliate, mancate, linguaScelta);

                } else if ("Ricomincia".equals(pulsanteFeedBack.getText())) {
                    pulsanteFeedBack.setText("Verifica");
                    clickati = false;
					resetParole();
                    for (int i = 0; i < 25; i++) {
                        pulsanteParole[i].setEnabled(true);
                    }
                    for (int i = 0; i < pulsantiSelected.length; i++) {
                        pulsanteParole[i].setBackground(null);
                        pulsantiSelected[i] = false;
                    }

                    mostraAnnuncioReset(linguaScelta);
                    selezione = 0;
                    giuste = 0;
                    sbagliate = 0;
                    mancate = 0;
                }
            }
           if ("Inglese".equals(linguaScelta)) {
                if ("Check".equals(pulsanteFeedBack.getText())) {
                    pulsanteFeedBack.setText("Restart");
                    clickati = true;

                    for (int i = 0; i < 25; i++) {
                        if (pulsantiSelected[i]) {
                            String testoPulsante = pulsanteParole[i].getText();
                            if (parolaTMP.equals(testoPulsante)) {
                                pulsanteParole[i].setBackground(COLORE_VERDE);
                                selezione++;
                                giuste++;
                            } else {
                                pulsanteParole[i].setBackground(COLORE_ROSSO);
                                selezione++;
                                sbagliate++;
                            }
                        } else {
                            String testoPulsante = pulsanteParole[i].getText();
                            if (parolaTMP.equals(testoPulsante)) {
                                pulsanteParole[i].setBackground(COLORE_GIALLO);
                                mancate++;
                            } else {
                                pulsanteParole[i].setBackground(null);
                            }
                        }
                    }
                    mostraAnnuncioFinale(selezione, giuste, sbagliate, mancate, linguaScelta);

                } else if ("Restart".equals(pulsanteFeedBack.getText())) {
                    pulsanteFeedBack.setText("Check");
                    clickati = false;
                    resetParole();

                    for (int i = 0; i < 25; i++) {
                        pulsanteParole[i].setEnabled(true);
                    }
                    for (int i = 0; i < pulsantiSelected.length; i++) {
                        pulsanteParole[i].setBackground(null);
                        pulsantiSelected[i] = false;
                    }
                    mostraAnnuncioReset(linguaScelta);
                    selezione = 0;
                    giuste = 0;
                    sbagliate = 0;
                    mancate = 0;
                }
            }
        }
    }



    private void scegliLingua() {
        Object[] lingue = {"Italiano", "Inglese"};
        linguaScelta = (String) JOptionPane.showInputDialog(null, "Seleziona la lingua:",
                "Scelta Lingua", JOptionPane.PLAIN_MESSAGE, null, lingue, lingue[0]);
    }

    private String getTestoLabel(String parolaTMP) {
        if ("Italiano".equals(linguaScelta)) {
            return "Cerca la parola " + parolaTMP;
        } else if ("Inglese".equals(linguaScelta)) {
            return "Find the word " + parolaTMP;
        }
        return "Lingua non supportata";
    }

    private void resetParole() {
        String[] contenuto = new String[25];

        try (BufferedReader br = new BufferedReader(new FileReader("parole_" + linguaScelta + ".txt"))) {
            String linea;
            int index = 0;
			pannelloPULSANTI.removeAll();
			
            while ((linea = br.readLine()) != null && index < 25) {
                contenuto[index++] = linea;
            }

            for (int i = 0; i < 22; i++) {
                pulsanteParole[i] = new JButton(contenuto[i]);
                pulsanteParole[i].setPreferredSize(new Dimension(50, 50));
                pulsanteParole[i].addActionListener(new ButtonClickListener(i));
                pannelloPULSANTI.add(pulsanteParole[i]);
            }

            Random rand = new Random();
            int randomIndex = rand.nextInt(index);

            for (int i = 22; i < 25; i++) {
                pulsanteParole[i] = new JButton(contenuto[randomIndex]);
                pulsanteParole[i].setPreferredSize(new Dimension(50, 50));
                pulsanteParole[i].addActionListener(new ButtonClickListener(i));
                pannelloPULSANTI.add(pulsanteParole[i]);
            }

            parolaTMP = contenuto[randomIndex];
            mischiaPulsanti();
            label.setText(getTestoLabel( parolaTMP));

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
	private void mischiaPulsanti() {
		List<JButton> pulsantiList = new ArrayList<>();
		Collections.addAll(pulsantiList, pulsanteParole);
		Collections.shuffle(pulsantiList);
		pannelloPULSANTI.removeAll();
		pulsantiList.forEach(pannelloPULSANTI::add);
		pannelloPULSANTI.revalidate();
		pannelloPULSANTI.repaint();
}

    private void mostraAnnuncioFinale(int selezione, int giuste, int sbagliate, int mancate, String linguaScelta) {
        if (linguaScelta.equals("Italiano")) {
            String messaggio = "Hai selezionato " + selezione + " parole\n" +
                    "• Parole corrette: " + giuste + " " +
                    "\n• Parole sbagliate: " + sbagliate + " " +
                    "\n• Parole mancate: " + mancate;

            JOptionPane.showMessageDialog(null, messaggio, "Risultati", JOptionPane.INFORMATION_MESSAGE);

        } else if (linguaScelta.equals("Inglese")) {
            String messaggio = "You selected " + selezione + " words\n" +
                    "• Correct words: " + giuste + " " +
                    "\n• Incorrect words: " + sbagliate + " " +
                    "\n• Missed words: " + mancate;

            JOptionPane.showMessageDialog(null, messaggio, "Result", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void mostraAnnuncioReset(String linguaScelta) {
        if (linguaScelta.equals("Italiano")) {
            String messaggio = "Hai selezionato il tasto ricomincia, ecco il gioco da 0!";
            JOptionPane.showMessageDialog(null, messaggio, "Ricomincia", JOptionPane.INFORMATION_MESSAGE);

        } else if (linguaScelta.equals("Inglese")) {
            String messaggio = "You selected the restart button, here's the game from the beginning!";
            JOptionPane.showMessageDialog(null, messaggio, "Restart", JOptionPane.INFORMATION_MESSAGE);
        }
	}
}
