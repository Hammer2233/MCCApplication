package main;

import java.awt.EventQueue;
import javax.swing.JFrame;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.net.URL;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.GridBagConstraints;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.JOptionPane;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public class applicationWindow extends JFrame implements ActionListener
{
    //declaring variables for the GUI
    public static JFrame frame = new JFrame("MCC");
    private JPanel mainAppBody;
    public static JLabel labelVersion;
    private static JPanel bottomButtonPanel;
    
    //Jpanels
    private static JPanel topButtonPanel;
    private static JPanel middleButtonPanel;
    private static JPanel imagePanel;
    private static JPanel bottomMidButtonsPanel;
    private static JPanel westPanel;
    private static JPanel centerPanel;

    private static JButton archiveChannels;
    private static JButton fullMirthExport;
    private static JButton checkUsernameButton;
    private static JButton changeUNandPW;
    private static JButton changeBackupPath;
    private static JButton changeMirthDirPath;
    private static JButton exportChanInfo;
    private static JButton exportMirthConfigInfo;
    private static JButton mccInfoButton;
    private static JButton moreFunctions;
    private JButton exitApplication;
    private static JPasswordField commandPWSpace;
    private JButton runCommand;
    private static JLabel cmdPWLabel;
    private static ImageIcon iconImg = null;
    
    private static boolean toggleEnabled = false;
    private static boolean readThemeFromConfigFile = false;
    private static boolean devLogSet = false;
    private static boolean backupRunForBlowout = false;

    private static JTextArea logTextArea = new JTextArea(5,10);
    private static JScrollPane logTextScroll;
    
    private static int popupNo = 0;
    
    //variables for the mcc.config file
    private static String loadTheme = "LIGHT";
    private static boolean sftpGenStatus = true;
    private static boolean mccBackupGenStatus = true;

    public static void main(String[] args)
    {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
              (new applicationWindow()).setVisible(true);
            }
          });
        System.out.println("Starting MCC");
        logCommands.exportDevLogItem("Starting MCC");
    }

    private applicationWindow()
    {
        guiBuilder();
    }

    private void guiBuilder()
    {
        setLayout(new BorderLayout());
        this.labelVersion = new JLabel();
        
        // button area. West of application
        //change for each version
        setTitle("MCC -2.2.10");
        westPanel = new JPanel();
        JPanel fillerPanel = new JPanel();
        fillerPanel.setPreferredSize(new Dimension(100, 95));
        fillerPanel.setBackground(new java.awt.Color(214, 216, 233));
        
        //gridbag setup for top buttons
        GridBagLayout topButtonGridbag = new GridBagLayout();
        topButtonPanel = new JPanel();
        topButtonPanel.setLayout(topButtonGridbag);
        topButtonPanel.setBackground(new java.awt.Color(214, 216, 233));
        GridBagConstraints topGBC = new GridBagConstraints();

        topGBC.fill = GridBagConstraints.BOTH;
        topGBC.weightx = 1.0;
        topGBC.weighty = 1.0;
        topGBC.insets = new Insets(2, 2, 2, 2);

        westPanel.setLayout(new FlowLayout());

        topGBC.gridx = 0;
        topGBC.gridy = 0;
        topGBC.gridwidth = 1; 
        topGBC.gridheight = 1;
        archiveChannels = new JButton("EXPORT CHANNELS");
        archiveChannels.addActionListener(new backupChannels());
        archiveChannels.setForeground(new java.awt.Color(0,196,3));
        archiveChannels.setBackground(new java.awt.Color(238, 255, 243));
        topButtonPanel.add(archiveChannels, topGBC);
        //westPanel.add(archiveChannels);

        topGBC.gridx = 1;
        exportChanInfo = new JButton("[?]");
        exportChanInfo.addActionListener(new returnExportChannelInfo());
        topButtonPanel.add(exportChanInfo, topGBC);

        topGBC.gridx = 0;
        topGBC.gridy = 1;
        fullMirthExport = new JButton("EXPORT MIRTH CONFIG");
        fullMirthExport.addActionListener(new createFullMirthBackup());
        fullMirthExport.setForeground(new java.awt.Color(205, 0, 224));
        fullMirthExport.setBackground(new java.awt.Color(253, 238, 255));
        topButtonPanel.add(fullMirthExport, topGBC);

        topGBC.gridx = 1;
        exportMirthConfigInfo = new JButton("[?]");
        exportMirthConfigInfo.addActionListener(new returnMirthConfigExportInfo());
        topButtonPanel.add(exportMirthConfigInfo, topGBC);

        westPanel.add(topButtonPanel);
        
        //gridbag setup for bottom buttons        
        GridBagLayout middleButtonGridbag = new GridBagLayout();
        middleButtonPanel = new JPanel();
        middleButtonPanel.setLayout(middleButtonGridbag);
        middleButtonPanel.setBackground(new java.awt.Color(214, 216, 233));
        GridBagConstraints midGBC = new GridBagConstraints();

        midGBC.fill = GridBagConstraints.BOTH;
        midGBC.weightx = 1.0;
        midGBC.weighty = 1.0;
        midGBC.insets = new Insets(2, 2, 2, 2);

        checkUsernameButton = new JButton("CHECK UN");
        checkUsernameButton.addActionListener(new checkUsername());
        checkUsernameButton.setForeground(new java.awt.Color(0, 165, 224));
        checkUsernameButton.setBackground(new java.awt.Color(238, 252, 255));
        westPanel.add(checkUsernameButton);

        changeUNandPW = new JButton("RESET UN/PW");
        changeUNandPW.addActionListener(new resetUNandPW());
        changeUNandPW.setForeground(new java.awt.Color(0, 165, 224));
        changeUNandPW.setBackground(new java.awt.Color(238, 252, 255));
        westPanel.add(changeUNandPW);

        midGBC.gridx = 0;
        midGBC.gridy = 0;
        midGBC.gridwidth = 1; 
        midGBC.gridheight = 1;
        changeBackupPath = new JButton("CHANGE BACKUP PATH");
        changeBackupPath.addActionListener(new changeBackupDir());
        changeBackupPath.setForeground(new java.awt.Color(140, 93, 6));
        changeBackupPath.setBackground(new java.awt.Color(252, 233, 204));
        middleButtonPanel.add(changeBackupPath, midGBC);

        midGBC.gridx = 0;
        midGBC.gridy = 1;
        changeMirthDirPath = new JButton("CHANGE MIRTH PATH");
        changeMirthDirPath.addActionListener(new changeMirthDBDir());
        changeMirthDirPath.setForeground(new java.awt.Color(140, 93, 6));
        changeMirthDirPath.setBackground(new java.awt.Color(252, 233, 204));
        middleButtonPanel.add(changeMirthDirPath, midGBC);
        
        midGBC.gridx = 0;
        midGBC.gridy = 2;
        moreFunctions = new JButton("[MORE FUNCTIONS]");
        moreFunctions.addActionListener(new moreActionsCall());
        moreFunctions.setForeground(new java.awt.Color(140, 93, 6));
        moreFunctions.setBackground(new java.awt.Color(252, 233, 204));
        middleButtonPanel.add(moreFunctions, midGBC);
        
        westPanel.add(middleButtonPanel);
        westPanel.add(labelVersion);
        
        //JPanel for image
        imagePanel = new JPanel();
        imagePanel.setBackground(new java.awt.Color(214, 216, 233));
        imagePanel.setLayout(topButtonGridbag);
        
        topGBC.gridx = 0;
        topGBC.gridy = 0;
        
        JLabel label = new JLabel();
        label.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/MCC-logo.png")).getImage().getScaledInstance(215, 100, Image.SCALE_DEFAULT)));
        
        iconImg = new ImageIcon(getClass().getResource("/MCC-Icon.png"));
		ImageIcon icon = new ImageIcon(getClass().getResource("/MCC-Icon.png"));
		setIconImage(icon.getImage());
        
		imagePanel.add(label, topGBC);
		westPanel.add(imagePanel);

        //new JPanel and GridBagLayout for left-mid section of application
        bottomMidButtonsPanel = new JPanel();
        bottomMidButtonsPanel.setBackground(new java.awt.Color(214, 216, 233));
        bottomMidButtonsPanel.setLayout(topButtonGridbag);
        
        topGBC.gridx = 0;
        topGBC.gridy = 0;

        topGBC.gridx = 0;
        topGBC.gridy = 1;
        exitApplication = new JButton("EXIT");
        exitApplication.setPreferredSize(new Dimension(165,27));
        exitApplication.addActionListener(new exitApplication());
        exitApplication.setForeground(new java.awt.Color(240,40,40));
        exitApplication.setBackground(new java.awt.Color(255, 238, 238));
        bottomMidButtonsPanel.add(exitApplication, topGBC);
        
        topGBC.gridx = 1;
        mccInfoButton = new JButton("[?]");
        mccInfoButton.addActionListener(new returnMCCInfo());
        bottomMidButtonsPanel.add(mccInfoButton, topGBC);

        westPanel.add(bottomMidButtonsPanel);

        //new JPanel for the bottom containing the command area and 
        bottomButtonPanel = new JPanel();
        bottomButtonPanel.setBackground(new java.awt.Color(214, 216, 233));
        bottomButtonPanel.setLayout(topButtonGridbag);

        topGBC.gridx = 0;
        topGBC.gridy = 0;
        cmdPWLabel = new JLabel("PW/CMD:");
        bottomButtonPanel.add(cmdPWLabel, topGBC);

        topGBC.gridx = 1;
        topGBC.gridy = 0;
        commandPWSpace = new JPasswordField(14); 
        commandPWSpace.getInputMap(JComponent.WHEN_FOCUSED).put(KeyStroke.getKeyStroke("ENTER"), "enterKeyPressed");
        commandPWSpace.getActionMap().put("enterKeyPressed", new AbstractAction() 
        {
            @Override
            public void actionPerformed(ActionEvent e) 
            {
                pwCMDEntered(commandPWSpace.getText());
            }
        });

        bottomButtonPanel.add(commandPWSpace, topGBC);

        westPanel.add(bottomButtonPanel);
        
        westPanel.setBackground(new java.awt.Color(214, 216, 233));
        westPanel.setPreferredSize(new Dimension(230, 100)); // Preferred size for the panel

        add(westPanel, BorderLayout.WEST);

        //Log area (center)
        centerPanel = new JPanel();
        //logTextArea = new JTextArea(5,10);
        logTextArea.setLineWrap(true);
        logTextArea.setEditable(false);
        
        ((javax.swing.text.DefaultCaret) logTextArea.getCaret()).setUpdatePolicy(javax.swing.text.DefaultCaret.ALWAYS_UPDATE);

        logTextScroll = new JScrollPane(logTextArea);
        logTextScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        logTextScroll.setPreferredSize(new Dimension(820,360));
        
        centerPanel.setVisible(true);
        centerPanel.add(logTextScroll);
        centerPanel.setPreferredSize(new Dimension(830, 370));
        //centerPanel.add(labelVersion);
        add(centerPanel, BorderLayout.CENTER);
        
        //sets theme to anything other than the OG
        //currently set to "lite"
        //changeTheme(2, "startedApp");
        //End setting theme
        
        toggleButtons(toggleEnabled);
        pack();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
        
        //loads theme from config file if detected
        checkForConfigFile();
    }
    
    private static class returnMCCInfo implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
        	JOptionPane.showMessageDialog(labelVersion, "==========================M.C.C.==========================\nMCC (Mirth Configuration Creator)\nProgrammed by Caleb Meyers\n\nMascot: Octopus 'Cam', have you 'Checked Access to Mirth'?\nRun a Cam on affected client's databases\n\nMCC provides multiple recovery options\nJAVA Version: 8+\nOS: Tested Windows XP+\nMirth: Tested Version 3.0.1+");
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) 
    {
        throw new UnsupportedOperationException("Unimplemented method 'actionPerformed'");
    }
    
    //button action listeners

    private static class backupChannels implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            Object[] options = { "YES - INCLUDE CodeTemplates", "NO - EXPORT CHANNEL ONLY" };
            int exportCTLsTF = JOptionPane.showOptionDialog(labelVersion, "Export Mirth Channels\nIncluding Code Templates requires extra clicks when importing channels into Mirth.\nIf you choose no, be sure to import the code template library manually\nInclude the Code Templates in the channel export?", "EXPORT MIRTH CHANNEL", 0, 2, null, options, options[1]);
            if (exportCTLsTF == 0)
            {
                channelExport.includeCodeTemplates("YES");
                runChannelExport();
            }
            else if(exportCTLsTF == 1)
            {
                channelExport.includeCodeTemplates("NO");
                runChannelExport();
            }
            channelExport.includeCodeTemplates("NO");
        }
    }

    //Updated in 2.2.10 to enable the loading bar
    public static String runChannelExport() 
    {        
        runTaskWithLoading(labelVersion, () -> 
        {        
            String serviceState = Main.checkMirthService();
            String host = Main.returnHost();
            
            boolean changedDirCheck = Main.changedDirTF();
            
            if (changedDirCheck) 
            {
                executeExport(host);
            } 
            else 
            {
                if ("STOPPED".equalsIgnoreCase(serviceState)) 
                {
                    executeExport(host);
                } 
                else if ("STARTED".equalsIgnoreCase(serviceState)) 
                {
                    logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
                    
                    javax.swing.SwingUtilities.invokeLater(() -> 
                        JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue")
                    );
                } 
                else 
                {
                    logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
                }
            }
            killConnection(host);   
        });
        return "exported channels";
    }

    
    private static class createFullMirthBackup implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
        	runTaskWithLoading(labelVersion, () -> 
            {
	        	String serviceState = Main.checkMirthService();
	        	String host = Main.returnHost();
	        	
	        	//added in 2.2.3
	        	boolean changedDirCheck = Main.changedDirTF();
	        	if (changedDirCheck) 
	            {
	        		executeFullExport(host);
	            } 
	            else 
	            {
	                if ("STOPPED".equalsIgnoreCase(serviceState)) 
	                {
	                    executeFullExport(host);
	                } 
	                else if ("STARTED".equalsIgnoreCase(serviceState)) 
	                {
	                    logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
	                    
	                    javax.swing.SwingUtilities.invokeLater(() -> 
	                        JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue")
	                    );
	                } 
	                else 
	                {
	                    logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
	                }
	            }
	            killConnection(host);  
            });	
        }
    }

    public static String setLogWindow()
    {
        String fullLog = logCommands.exportCurrentLogToWindow();
        logTextArea.setText(fullLog);
        return "";
    }

    private static class checkUsername implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            logCommands.exportToLog("Running Query for current Mirth username");
            String host = Main.returnHost();
            String serviceState = Main.checkMirthService();
            
            //added in 2.2.3
        	boolean changedDirCheck = Main.changedDirTF();
        	if(changedDirCheck == true)
        	{
        		SQLCommand.checkUN(host);
            	int howManyUsernames = SQLCommand.unArraySize();
	            
	            if(howManyUsernames > 1)
	            {
	            	String unList = "";
	            	for(int i=0;i<howManyUsernames;i++)
	            	{
	            		int currenti = i;
	            		String currentUn = SQLCommand.readUsernameArraylist(i);
	            		String currentPw = SQLCommand.readPasswordArrayList(i);
	            		logCommands.exportToLog(howManyUsernames + " USERNAMES FOUND: #" + (currenti+1) + ": " + currentUn);
	            		logCommands.exportDevLogItem("User #" + (currenti+1) + " Password: " + currentPw);
	                    String formattedUN = "'" + currentUn + "'";
	                    unList = unList + formattedUN + "\n";
	            	}
	            	JOptionPane.showMessageDialog(labelVersion, "Usernames are: \n" + unList);
	            }
	            else
	            {
	            	String currentUsername = SQLCommand.readUsernameArraylist(howManyUsernames-1);
            		String currentPw = SQLCommand.readPasswordArrayList(howManyUsernames-1);
	            	logCommands.exportToLog("CURRENT USERNAME: " + currentUsername);
	            	logCommands.exportDevLogItem("User PW: " + currentPw);
	                JOptionPane.showMessageDialog(labelVersion, "Username is: '" + currentUsername + "'");
	            }
	            killConnection(host);
        	}
        	else
        	{
        		if(serviceState == "STOPPED")
            	{
                	SQLCommand.checkUN(host);
                	int howManyUsernames = SQLCommand.unArraySize();
    	            
    	            if(howManyUsernames > 1)
    	            {
    	            	String unList = "";
    	            	for(int i=0;i<howManyUsernames;i++)
    	            	{
    	            		int currenti = i;
    	            		String currentUn = SQLCommand.readUsernameArraylist(i);
    	            		String currentPw = SQLCommand.readPasswordArrayList(i);
    	            		logCommands.exportToLog(howManyUsernames + " USERNAMES FOUND: #" + (currenti+1) + ": " + currentUn);
    	            		logCommands.exportDevLogItem("User #" + (currenti+1) + " Password: " + currentPw);
    	                    String formattedUN = "'" + currentUn + "'";
    	                    unList = unList + formattedUN + "\n";
    	            	}
    	            	JOptionPane.showMessageDialog(labelVersion, "Usernames are: \n" + unList);
    	            }
    	            else
    	            {
    	            	String currentUsername = SQLCommand.readUsernameArraylist(howManyUsernames-1);
                		String currentPw = SQLCommand.readPasswordArrayList(howManyUsernames-1);
    	            	logCommands.exportToLog("CURRENT USERNAME: " + currentUsername);
    	            	logCommands.exportDevLogItem("User PW: " + currentPw);
    	                JOptionPane.showMessageDialog(labelVersion, "Username is: '" + currentUsername + "'");
    	            }
    	            killConnection(host);
            	}
                else if(serviceState == "STARTED")
            	{
            		logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
            		JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue");
            	}
            	else
            	{
            		logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
            	}
        	}          
        }
    }

    private static class changeBackupDir implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            logCommands.exportToLog("Changing Mirth backup directory");
            String newPath = getOverrideDir("Change Mirth Export Backup Destination:");
            if(newPath == "NO CHANGES MADE")
            {
                logCommands.exportToLog("NO CHANGES MADE TO BACKUP DIRECTORY");
            }
            else
            {
                logCommands.exportToLog("Backup Path Changed: " + newPath);
                Main.setChangedBackup(newPath);
            }
        }
    }

    public static String getOverrideDir(String Dialog) 
    {
      String folderPath;
      JFileChooser changeFolder = new JFileChooser("C:\\");
      changeFolder.setDialogTitle(Dialog);
      changeFolder.setFileSelectionMode(1);
      changeFolder.setAcceptAllFileFilterUsed(false);
      if (changeFolder.showOpenDialog(labelVersion) == 0) 
      {
        folderPath = changeFolder.getSelectedFile().getAbsolutePath() + "\\";
        //Main.setChangedBackup(folderPath);
        return folderPath;
      } 
      else 
      {
        folderPath = "";
        return "NO CHANGES MADE";
      }
    }

    private static class changeMirthDBDir implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            logCommands.exportToLog("Changing Target Mirth database directory");
            Object[] options = { "CONTINUE", "CANCEL" };
            int changeMirthDBLocation = JOptionPane.showOptionDialog(labelVersion, "When choosing the new DB directory\ndo not select the 'mirthdb' folder.\n\nPath Examples:\n'C:\\Program Files\\Mirth Connect\\appdata'\n'C:\\Program Files\\Mirth Connect'", "EXPORT MIRTH CHANNEL", 0, 2, null, options, options[1]);
            if (changeMirthDBLocation == 0)
            {
                System.out.println("ACKd");
                String newPath = getOverrideDir("Change target Mirth database Destination:");
                if(newPath == "NO CHANGES MADE")
                {
                    logCommands.exportToLog("NO CHANGES MADE TO TARGET DB DIRECTORY");
                }
                else
                {
                    logCommands.exportToLog("Target DB Path Changed: " + newPath);
                    Main.setChangedMirthDB(newPath);
                }
            }
            else if(changeMirthDBLocation == 1)
            {
                System.out.println("CANCELLED");
                logCommands.exportToLog("NO CHANGES MADE TO TARGET DB DIRECTORY");
            }
        }
    }

    private static class resetUNandPW implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            String host = Main.returnHost();
            logCommands.exportToLog("Changing Mirth username and password to defaults");
            Object[] options = { "CONTINUE", "CANCEL" };
            int changeMirthUN = JOptionPane.showOptionDialog(labelVersion, "Reset Mirth USERNAME and PASSWORD\nNOTES:\n -This will reset to 'admin' defaults\n -Program must be ran as admin via the batch file", "CHANGE MIRTH UN/PW", 0, 2, null, options, options[1]);
        	String serviceState = Main.checkMirthService();
        	
        	//added in 2.2.3
        	boolean changedDirCheck = Main.changedDirTF();
        	if(changedDirCheck == true)
        	{
        		if (changeMirthUN == 0)
                {
                	SQLCommand.checkUN(host);
                	int whichUsername = SQLCommand.unArraySize();
                	
                	if(whichUsername > 1)
                	{
                		ArrayList listOfUsernames = new ArrayList<Object>(SQLCommand.returnArraylist());
                		Object[] unOptions = listOfUsernames.toArray();
                        int selectedUsername = JOptionPane.showOptionDialog(labelVersion, "Multiple Mirth usernames detected.\nPlease select the username to update:\n", "SELECT USERNAME TO CHANGE", 0, 2, null, unOptions, unOptions[1]);
                        if(selectedUsername < 0)
                        {
                        	logCommands.exportToLog("Username and Password NOT changed");
                        }
                        else
                        {
                        	SQLCommand.resetUsernamePassword(host, selectedUsername+1);
                        }
                	}
                	else
                	{
                		System.out.println("CHOSE TO CHANGE PW");
                		logCommands.exportDevLogItem("CHOSE TO CHANGE PW");
                        SQLCommand.resetUsernamePassword(host, 1);
                	}
                    killConnection(host);
                }
                else if(changeMirthUN == 1)
                {
                    System.out.println("NO CHANGE TO PW");
                    logCommands.exportDevLogItem("NO CHANGE TO PW");
                    logCommands.exportToLog("Username and Password NOT changed");
                }
        	}
        	else
        	{
        		if(serviceState == "STOPPED")
            	{
                    if (changeMirthUN == 0)
                    {
                    	SQLCommand.checkUN(host);
                    	int whichUsername = SQLCommand.unArraySize();
                    	
                    	if(whichUsername > 1)
                    	{
                    		ArrayList listOfUsernames = new ArrayList<Object>(SQLCommand.returnArraylist());
                    		Object[] unOptions = listOfUsernames.toArray();
                            int selectedUsername = JOptionPane.showOptionDialog(labelVersion, "Multiple Mirth usernames detected.\nPlease select the username to update:\n", "SELECT USERNAME TO CHANGE", 0, 2, null, unOptions, unOptions[1]);
                            if(selectedUsername < 0)
                            {
                            	logCommands.exportToLog("Username and Password NOT changed");
                            }
                            else
                            {
                            	SQLCommand.resetUsernamePassword(host, selectedUsername+1);
                            }
                    	}
                    	else
                    	{
                    		System.out.println("CHOSE TO CHANGE PW");
                    		logCommands.exportDevLogItem("CHOSE TO CHANGE PW");
                            SQLCommand.resetUsernamePassword(host, 1);
                    	}
                        killConnection(host);
                    }
                    else if(changeMirthUN == 1)
                    {
                        System.out.println("NO CHANGE TO PW");
                        logCommands.exportToLog("Username and Password NOT changed");
                    }
            	}
            	else if(serviceState == "STARTED")
            	{
            		logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
            		JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue");
            	}
            	else
            	{
            		logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
            	}
        	}
        }
    }

    private static class returnExportChannelInfo implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            JOptionPane.showMessageDialog(labelVersion, "Exporting channels gives you 2 export options:\n\n1. Exporting WITH Code Template Libraries.\n  -Including code templates requires extra clicks during the channel import portion of the recovery\n  -Exports separate XML copies of CodeTemplate Libraries to the backup directory\n\n2. Export WITHOUT Code Template Libraries\n  -Offers a faster channel import. Be sure to import CodeTemplate Libraries manually\n  NOTE: ChannelMetadata such as enabled/disabled, pruning settings, etc. will still be included");
        }
    }

    private static class returnMirthConfigExportInfo implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            JOptionPane.showMessageDialog(labelVersion, "Exporting Mirth Configurations will include:\n\n1. Channel exports WITHOUT CodeTemplate Libraries\n2. Complete CodeTemplate Library exports\n3. 1 full Mirth Configuration XML file\n4. (If present) A copy of the 'mirth.properties' file \n     from the appdata folder");
        }
    }

    private static class exitApplication implements ActionListener
    {
        @Override
        public void actionPerformed(ActionEvent e)
        {
            logCommands.exportToLog("EXITING APPLICATION");
            System.exit(0);
        }
    }

    //command area
    private static String pwCMDEntered(String currentText)
    {
        String captured = currentText;
        //System.out.println("CAPTURED TEXT: " + captured);
        commandPWSpace.setText("");

        //events for each possible password/command
        String[] validCommands = {getMCCPassword(), "lock", "changemirthpw", "theme", "enablebackup", "tablesize", "devlog"};
        for(int i=0;i<validCommands.length;i++)
        {
            if(captured.toLowerCase().equals(validCommands[i]) && i==0 && toggleEnabled == false)
            {
                toggleEnabled = true;
                toggleButtons(toggleEnabled);
                logCommands.exportToLog("Password correct - Enabling buttons");
                //locks the application after 5 minutes from launch time
                new java.util.Timer().schedule( 
                        new java.util.TimerTask() {
                            @Override
                            public void run() 
                            {
                            	if(toggleEnabled != false)
                            	{
                            		toggleEnabled = false;
                                	toggleButtons(toggleEnabled);
                                	logCommands.exportToLog("AUTO-LOCKING FOR SECURITY AFTER 5 MINUTES");
                                	logCommands.exportToLog("Please enter password to continue");
                            	}
                            }}, 300000);
            }
            if(captured.toLowerCase().equals(validCommands[i]) && i==1)
            {
            	System.out.println("LOCKING BUTTONS");
            	logCommands.exportToLog("LOCKING BUTTONS");
            	toggleEnabled = false;
            	toggleButtons(toggleEnabled);
            }
            if(captured.toLowerCase().equals(validCommands[i]) && i==2)
            {
            	System.out.println("UPDATING UN and PW");
            	String serviceStatus = Main.checkMirthService();
            	String host = Main.returnHost();
            	
            	//added in 2.2.3
            	boolean changedDirCheck = Main.changedDirTF();
            	if(changedDirCheck == true)
            	{
            		SQLCommand.checkUN(host);
                	int whichUsername = SQLCommand.unArraySize();
                	
                	if(whichUsername > 1)
                	{
                		ArrayList listOfUsernames = new ArrayList<Object>(SQLCommand.returnArraylist());
                		Object[] unOptions = listOfUsernames.toArray();
                        int selectedUsername = JOptionPane.showOptionDialog(labelVersion, "Multiple Mirth usernames detected.\nPlease select the username to update:\n", "SELECT USERNAME TO CHANGE", 0, 2, null, unOptions, unOptions[1]);
                        if(selectedUsername < 0)
                        {
                        	logCommands.exportToLog("Username and Password NOT changed");
                        }
                        else
                        {
                        	SQLCommand.changeUNandPWCMD(host, selectedUsername+1);
                        }
                	}
                	else
                	{
                		SQLCommand.changeUNandPWCMD(host, 1);
                	}            		
            		killConnection(host);
            	}
            	else
            	{
            		if(serviceStatus.equals("STOPPED"))
                	{
                		SQLCommand.checkUN(host);
                    	int whichUsername = SQLCommand.unArraySize();
                    	
                    	if(whichUsername > 1)
                    	{
                    		ArrayList listOfUsernames = new ArrayList<Object>(SQLCommand.returnArraylist());
                    		Object[] unOptions = listOfUsernames.toArray();
                            int selectedUsername = JOptionPane.showOptionDialog(labelVersion, "Multiple Mirth usernames detected.\nPlease select the username to update:\n", "SELECT USERNAME TO CHANGE", 0, 2, null, unOptions, unOptions[1]);
                            if(selectedUsername < 0)
                            {
                            	logCommands.exportToLog("Username and Password NOT changed");
                            }
                            else
                            {
                            	SQLCommand.changeUNandPWCMD(host, selectedUsername+1);
                            }
                    	}
                    	else
                    	{
                    		SQLCommand.changeUNandPWCMD(host, 1);
                    	}            		
                		killConnection(host);
                	}
                	else if(serviceStatus.equals("STARTED"))
                	{
                		logCommands.exportToLog("SERVICE STATUS: -" + serviceStatus+". ERROR- Stop the Mirth service before proceeding");
                	}
                	else
                	{
                		logCommands.exportToLog("SERVICE STATUS: -" + serviceStatus+". ERROR- check service status and try again");
                	}
            	}    
            }
            if(captured.toLowerCase().equals(validCommands[i]) && i==3)
            {
            	showThemeMenu();
            	
//            	Object[] options = { "Original", "Dark", "Light", "Ocean", "Bad lands", "Merby", "Ravens", "Mint", "GameCube"};
//                int changeThemeChoice = JOptionPane.showOptionDialog(labelVersion, "Select Theme from Options Below:", "THEME SELECTION", 0, 2, iconImg, options, options[1]);
//                if(changeThemeChoice >=0)
//                {
//                	changeTheme(changeThemeChoice, options[changeThemeChoice].toString());
//                }
//                System.out.println("Chosen: " + changeThemeChoice);                   
            }
            if(captured.toLowerCase().equals(validCommands[i]) && i==4)
            {
            	logCommands.exportToLog("Please select the backup destination");
            	String autoBackupPath;
                JFileChooser chooseFolder = new JFileChooser("C:\\");
                chooseFolder.setDialogTitle("SELECT DESTINATION FOR BACKUP");
                chooseFolder.setFileSelectionMode(1);
                chooseFolder.setAcceptAllFileFilterUsed(false);
                if (chooseFolder.showOpenDialog(labelVersion) == 0) 
                {
                	autoBackupPath = chooseFolder.getSelectedFile().getAbsolutePath() + "\\";
                	logCommands.exportToLog("Destination selected: " + autoBackupPath);
                	
                	File backupDir = new File(autoBackupPath+"-MCC Sidekick-Mirth Backups-\\-backupConfigSettings-");
                	                	
                	if(backupDir.exists())
                	{
                		logCommands.exportToLog("FILES FOUND IN SPECIFIED DIRECTORY");
                		Object[] options = {"OVERWRITE", "CANCEL"};
                        int changeThemeChoice = JOptionPane.showOptionDialog(labelVersion, "MCC Backup configuration files detected in the specified directory:\n'"+autoBackupPath+"'.\nOverwrite files in the directory?\n\nNOTE: THIS WILL OVERWRITE ANY CURRENT BACKUP CONFIGURATIONS IN\nTHE 'backupConfigurationSettings.mcc' FILE", "OVERWRITE DIRECTORY?", 0, 2, null, options, options[1]);
                        if(changeThemeChoice == 0)
                        {
                        	for(File file: backupDir.listFiles()) 
                        	{
                        	    if (!file.isDirectory()) 
                        	    {
                        	        file.delete();
                        	    }
                        	}
                        	enableAutoBackups(autoBackupPath+"-MCC Sidekick-Mirth Backups-\\");
                        }
                        else
                        {
                        	logCommands.exportToLog("OPERATION CANCELLED");
                        	logCommands.exportToLog("FILES IN '" + autoBackupPath + "' NOT TOUCHED");
                        }
                	}
                	else
                	{
                		backupDir.getParentFile().mkdirs();
                    	backupDir.mkdirs();
                    	enableAutoBackups(autoBackupPath+"-MCC Sidekick-Mirth Backups-\\");
                	}
                } 
                else 
                {
                	autoBackupPath = "";
                	logCommands.exportToLog("NO DESTINATION SELECTED. Auto-Backup setup cancelled");
                }
                System.out.println("autoBackupPath: " + autoBackupPath);
                logCommands.exportDevLogItem("autoBackupPath: " + autoBackupPath);
            }
            if(captured.toLowerCase().equals(validCommands[i]) && i==5)
            {            	
            	String host = "";
            	Object[] options = { "Mirth-Derby", "Postgres"};
                int databaseChoice = JOptionPane.showOptionDialog(labelVersion, "Select Database Type:", "DATABASE SELECTION", 0, 2, null, options, options[1]);
                if(databaseChoice < 0)
                {
                	logCommands.exportToLog("NO DATABASE SELECTED. Channel size query cancelled");
                }
                else if(databaseChoice == 0)
                {
                	logCommands.exportToLog("DATABASE CHOSEN: Mirth-Derby");
                	host = Main.returnHost();
                }
                else if(databaseChoice == 1)
                {
                	logCommands.exportToLog("DATABASE CHOSEN: Postgres");
                	host = SQLCommand.returnDBPathFromConfig();
                }
                
                if(databaseChoice >=0)
                {
                	logCommands.exportToLog("RUNNING TABLE INFORMATION QUERY");
                	SQLCommand.queryTableSpace(host);
                		
                	String outPutDisplay = "CHANNEL_NAME               TOTAL_BYTES          TABLE_NAME\n";
                	int queriedTableNum = SQLCommand.channelSizeArraySize();
               		for(int o=0; o<queriedTableNum;o++)
               		{
               			outPutDisplay = outPutDisplay + SQLCommand.returnQueryRow(o) + "\n";
               		}
               		JTextArea textArea = new JTextArea(outPutDisplay);
                    textArea.setEditable(false);
                    textArea.setLineWrap(true);
                    textArea.setWrapStyleWord(true);

                    JScrollPane scrollPane = new JScrollPane(textArea);
                    scrollPane.setPreferredSize(new Dimension(600, 200));

                    if(queriedTableNum >0)
                    {
                    	logCommands.exportToLog("QUERY COMPLETE. Please view the popup window");
                    	JOptionPane.showMessageDialog(null, scrollPane, "Channel Size", JOptionPane.PLAIN_MESSAGE);
                    }                    
                }            	
            }
            if(captured.toLowerCase().equals(validCommands[i]) && i==6)
            {  
            	Object[] options = { "ENABLE", "DISABLE"};
                int databaseChoice = JOptionPane.showOptionDialog(labelVersion, "Enable additional logging to the MCC-TRACE file?", "DEV LOGGING", 0, 2, null, options, options[1]);
                if(databaseChoice < 0)
                {
                	logCommands.exportToLog("DEV LOGGING CANCELLED");
                }
                else if(databaseChoice == 0)
                {
                	devLogSet = true;
                	logCommands.exportToLog("DEV LOGGING- ENABLED");
                }
                else if(databaseChoice == 1)
                {
                	devLogSet = false;
                	logCommands.exportToLog("DEV LOGGING- DISABLED");
                }
            }
        }

        return "Enter Was Pressed";
    }

    private static String getMCCPassword()
    {
        String currentPassword = "";

        SimpleDateFormat dateFormat;
        Date currentDate = new Date();
        dateFormat = new SimpleDateFormat("d");
        int currDayOfMonth = Integer.valueOf(dateFormat.format(currentDate))+5;

        //currentPassword = currDayOfMonth+"test"; //OLD TEST PASSWORD
        currentPassword = currDayOfMonth+"shells";

        return currentPassword;
    }
    
    private static String toggleButtons(boolean toggleEnabled)
    {
    	archiveChannels.setEnabled(toggleEnabled);
    	fullMirthExport.setEnabled(toggleEnabled);
    	checkUsernameButton.setEnabled(toggleEnabled);
    	changeUNandPW.setEnabled(toggleEnabled);
    	changeBackupPath.setEnabled(toggleEnabled);
    	changeMirthDirPath.setEnabled(toggleEnabled);
    	exportChanInfo.setEnabled(toggleEnabled);
    	exportMirthConfigInfo.setEnabled(toggleEnabled);
    	moreFunctions.setEnabled(toggleEnabled);
    	return "disabled";
    }
    
    //Sets up the scheduled backup directory
    private static String enableAutoBackups(String chosenPath)
    {
    	logCommands.exportToLog("Navigate to the folder to finish setup");

        // Ensure backup directory exists
        File targetDirectory = new File(chosenPath + "\\-backupConfigSettings-");
        if (!targetDirectory.exists()) 
        {
            targetDirectory.mkdirs(); // Create directories if they don't exist
        }

        // Create batch file
        try (PrintWriter batWriter = new PrintWriter(targetDirectory + "\\MCC-TARGET_ME.bat")) 
        {
            batWriter.print("@echo off\nset service=\"Mirth Connect Service\"\nnet stop %service%\n\nTIMEOUT /T 10\nTASKKILL /F /FI \"SERVICES eq Mirth Connect Service\"\n\nnet.exe session 1>NUL 2>&1\nif %ErrorLevel% equ 0 (\ncd /d %~dp0\nstart javaw -jar MCC-SIDEKICK.jar\n) else (\n    echo Batch file is NOT running as an Admin. Please run Batch file with Admin privileges.\n    pause\n)\n\nTIMEOUT /T 30\nnet start %service%\nTIMEOUT /T 4");
        } 
        catch (FileNotFoundException e) 
        {
            e.printStackTrace();
        }

        // Create configuration file and copy JAR
        try (PrintWriter configWriter = new PrintWriter(targetDirectory + "\\backupConfigurationSettings.mcc")) 
        {
            URL sideKick = applicationWindow.class.getResource("/MCC-SIDEKICK.jar");

            configWriter.print("--Altering the values below customizes the backup and retention when MCC-SIDEKICK runs\n--Be sure to target the \"MCC-TARGET_ME.bat\" file from Windows Task Scheduler as admin to run the backups\nDELETE BACKUP FILES OLDER THAN(Days): 30\nCURRENT BACKUP DIRECTORY: " + chosenPath);

            if (sideKick != null) 
            {
                try 
                {
                    copySidekickToDIR(sideKick, targetDirectory.getAbsolutePath() + "\\");
                } 
                catch (IOException e) 
                {
                    e.printStackTrace();
                }
            } 
            else 
            {
                System.err.println("MCC-SIDEKICK.jar could not be found in the JAR.");
            }
        } 
        catch (FileNotFoundException e) 
        {
            e.printStackTrace();
        }

        return "backup enabled";
    }
    
    private static void copySidekickToDIR(URL sideKick, String toPath) throws IOException 
    {
    	File outputFile = new File(toPath + "MCC-SIDEKICK.jar"); // Ensure you have the full file name
        try (InputStream inputStream = sideKick.openStream();
             FileOutputStream outputStream = new FileOutputStream(outputFile)) 
        {

            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) 
            {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
    }
    
    //changes colors of buttons and backgrounds
    private static String changeTheme(int chosenTheme, String themeName)
    {
    	if(themeName != "startedApp")
    	{
    		if(readThemeFromConfigFile == true)
    		{
    			readThemeFromConfigFile = false;
    		}
    		else
    		{
    			logCommands.exportToLog("THEME LOADED: -" + themeName);
    		}    	
    		loadTheme = themeName;
    		writeConfigFile();
    	}
    	    	
    	if(chosenTheme == 0)
    	{
    		//Original
    		//logarea colors
    		logTextArea.setBackground(Color.WHITE);
    		logTextArea.setForeground(Color.BLACK);
    		cmdPWLabel.setForeground(Color.BLACK);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(214, 216, 233));
    		middleButtonPanel.setBackground(new java.awt.Color(214, 216, 233));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(214, 216, 233));
    		bottomButtonPanel.setBackground(new java.awt.Color(214, 216, 233));
    		westPanel.setBackground(new java.awt.Color(214, 216, 233));
    		centerPanel.setBackground(new java.awt.Color(214, 216, 233));
    		imagePanel.setBackground(new java.awt.Color(214, 216, 233));

    		//buttons
    		archiveChannels.setForeground(new java.awt.Color(0,196,3));
    		archiveChannels.setBackground(new java.awt.Color(238, 255, 243));

    		fullMirthExport.setForeground(new java.awt.Color(205, 0, 224));
    		fullMirthExport.setBackground(new java.awt.Color(253, 238, 255));

    		checkUsernameButton.setForeground(new java.awt.Color(0, 165, 224));
    		checkUsernameButton.setBackground(new java.awt.Color(238, 252, 255));

    		changeUNandPW.setForeground(new java.awt.Color(0, 165, 224));
    		changeUNandPW.setBackground(new java.awt.Color(238, 252, 255));

    		changeBackupPath.setForeground(new java.awt.Color(140, 93, 6));
    		changeBackupPath.setBackground(new java.awt.Color(252, 233, 204));

    		changeMirthDirPath.setForeground(new java.awt.Color(140, 93, 6));
    		changeMirthDirPath.setBackground(new java.awt.Color(252, 233, 204));
    		
    		moreFunctions.setForeground(new java.awt.Color(138, 9, 82));
    		moreFunctions.setBackground(new java.awt.Color(255, 181, 223));
    	}
    	else if(chosenTheme == 1)
    	{
    		//Dark theme
    		logTextArea.setBackground(new java.awt.Color(23, 21, 59));
    		logTextArea.setForeground(Color.WHITE);
    		cmdPWLabel.setForeground(Color.WHITE);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(64, 64, 64));
    		middleButtonPanel.setBackground(new java.awt.Color(64, 64, 64));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(64, 64, 64));
    		bottomButtonPanel.setBackground(new java.awt.Color(64, 64, 64));
    		westPanel.setBackground(new java.awt.Color(64, 64, 64));
    		centerPanel.setBackground(new java.awt.Color(64, 64, 64));
    		imagePanel.setBackground(new java.awt.Color(64, 64, 64));

    		//buttons
    		archiveChannels.setForeground(Color.BLACK);
    		archiveChannels.setBackground(new java.awt.Color(3, 218, 198));

    		fullMirthExport.setForeground(Color.BLACK);
    		fullMirthExport.setBackground(new java.awt.Color(255, 125, 149));

    		checkUsernameButton.setForeground(new java.awt.Color(245, 245, 245));
    		checkUsernameButton.setBackground(new java.awt.Color(98, 0, 238));

    		changeUNandPW.setForeground(new java.awt.Color(245, 245, 245));
    		changeUNandPW.setBackground(new java.awt.Color(98, 0, 238));

    		changeBackupPath.setForeground(Color.BLACK);
    		changeBackupPath.setBackground(new java.awt.Color(187, 134, 252));

    		changeMirthDirPath.setForeground(Color.BLACK);
    		changeMirthDirPath.setBackground(new java.awt.Color(187, 134, 252));
    		
    		moreFunctions.setForeground(Color.BLACK);
    		moreFunctions.setBackground(new java.awt.Color(255, 101, 0));
    	}
    	else if(chosenTheme == 2)
    	{
    		//light theme    		  		
    		logTextArea.setBackground(new java.awt.Color(255, 228, 201));
    		logTextArea.setForeground(Color.BLACK);
    		cmdPWLabel.setForeground(Color.BLACK);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(255, 247, 241));
    		middleButtonPanel.setBackground(new java.awt.Color(255, 247, 241));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(255, 247, 241));
    		bottomButtonPanel.setBackground(new java.awt.Color(255, 247, 241));
    		westPanel.setBackground(new java.awt.Color(255, 247, 241));
    		centerPanel.setBackground(new java.awt.Color(255, 247, 241));
    		imagePanel.setBackground(new java.awt.Color(255, 247, 241));

    		//buttons
    		archiveChannels.setForeground(Color.BLACK);
    		archiveChannels.setBackground(new java.awt.Color(231, 136, 149));

    		fullMirthExport.setForeground(Color.BLACK);
    		fullMirthExport.setBackground(new java.awt.Color(255, 125, 149));

    		checkUsernameButton.setForeground(Color.BLACK);
    		checkUsernameButton.setBackground(new java.awt.Color(190, 209, 207));

    		changeUNandPW.setForeground(Color.BLACK);
    		changeUNandPW.setBackground(new java.awt.Color(190, 209, 207));

    		changeBackupPath.setForeground(Color.BLACK);
    		changeBackupPath.setBackground(new java.awt.Color(169, 181, 223));

    		changeMirthDirPath.setForeground(Color.BLACK);
    		changeMirthDirPath.setBackground(new java.awt.Color(169, 181, 223));
    		
    		moreFunctions.setForeground(Color.BLACK);
    		moreFunctions.setBackground(new java.awt.Color(205, 250, 219));
    	}
    	else if(chosenTheme == 3)
    	{
    		//Ocean theme
    		
    		logTextArea.setBackground(new java.awt.Color(32, 87, 129));
    		logTextArea.setForeground(Color.WHITE);
    		cmdPWLabel.setForeground(Color.BLACK);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(152, 210, 192));
    		middleButtonPanel.setBackground(new java.awt.Color(152, 210, 192));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(152, 210, 192));
    		bottomButtonPanel.setBackground(new java.awt.Color(152, 210, 192));
    		westPanel.setBackground(new java.awt.Color(152, 210, 192));
    		centerPanel.setBackground(new java.awt.Color(246, 248, 213));
    		imagePanel.setBackground(new java.awt.Color(152, 210, 192));

    		//buttons
    		archiveChannels.setForeground(Color.BLACK);
    		archiveChannels.setBackground(new java.awt.Color(45, 170, 158));

    		fullMirthExport.setForeground(Color.BLACK);
    		fullMirthExport.setBackground(new java.awt.Color(170, 185, 154));

    		checkUsernameButton.setForeground(Color.WHITE);
    		checkUsernameButton.setBackground(new java.awt.Color(32, 87, 129));

    		changeUNandPW.setForeground(Color.WHITE);
    		changeUNandPW.setBackground(new java.awt.Color(32, 87, 129));

    		changeBackupPath.setForeground(Color.BLACK);
    		changeBackupPath.setBackground(new java.awt.Color(102, 210, 206));

    		changeMirthDirPath.setForeground(Color.BLACK);
    		changeMirthDirPath.setBackground(new java.awt.Color(102, 210, 206));
    		
    		moreFunctions.setForeground(Color.BLACK);
    		moreFunctions.setBackground(new java.awt.Color(255, 170, 239));
    	}
    	else if(chosenTheme == 4)
    	{
    		//Bad lands theme    		
    		logTextArea.setBackground(new java.awt.Color(171, 68, 89));
    		logTextArea.setForeground(Color.WHITE);
    		cmdPWLabel.setForeground(Color.BLACK);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(249, 237, 105));
    		middleButtonPanel.setBackground(new java.awt.Color(249, 237, 105));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(249, 237, 105));
    		bottomButtonPanel.setBackground(new java.awt.Color(249, 237, 105));
    		westPanel.setBackground(new java.awt.Color(249, 237, 105));
    		centerPanel.setBackground(new java.awt.Color(106, 44, 112));
    		imagePanel.setBackground(new java.awt.Color(249, 237, 105));

    		//buttons
    		archiveChannels.setForeground(Color.BLACK);
    		archiveChannels.setBackground(new java.awt.Color(240, 138, 93));

    		fullMirthExport.setForeground(Color.BLACK);
    		fullMirthExport.setBackground(new java.awt.Color(229, 56, 136));

    		checkUsernameButton.setForeground(Color.WHITE);
    		checkUsernameButton.setBackground(new java.awt.Color(184, 59, 94));

    		changeUNandPW.setForeground(Color.WHITE);
    		changeUNandPW.setBackground(new java.awt.Color(184, 59, 94));

    		changeBackupPath.setForeground(Color.BLACK);
    		changeBackupPath.setBackground(new java.awt.Color(243, 113, 153));

    		changeMirthDirPath.setForeground(Color.BLACK);
    		changeMirthDirPath.setBackground(new java.awt.Color(243, 113, 153));
    		
    		moreFunctions.setForeground(Color.WHITE);
    		moreFunctions.setBackground(new java.awt.Color(125, 63, 212));
    	}
    	else if(chosenTheme == 5)
    	{
    		//Merby theme    		
    		logTextArea.setBackground(new java.awt.Color(254, 249, 205));
    		logTextArea.setForeground(Color.BLACK);
    		cmdPWLabel.setForeground(Color.WHITE);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(0, 51, 102));
    		middleButtonPanel.setBackground(new java.awt.Color(0, 51, 102));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(0, 51, 102));
    		bottomButtonPanel.setBackground(new java.awt.Color(0, 51, 102));
    		westPanel.setBackground(new java.awt.Color(0, 51, 102));
    		centerPanel.setBackground(new java.awt.Color(0, 51, 102));
    		imagePanel.setBackground(new java.awt.Color(0, 51, 102));

    		//buttons
    		archiveChannels.setForeground(Color.BLACK);
    		archiveChannels.setBackground(Color.WHITE);

    		fullMirthExport.setForeground(Color.BLACK);
    		fullMirthExport.setBackground(Color.WHITE);

    		checkUsernameButton.setForeground(Color.BLACK);
    		checkUsernameButton.setBackground(Color.WHITE);

    		changeUNandPW.setForeground(Color.BLACK);
    		changeUNandPW.setBackground(Color.WHITE);

    		changeBackupPath.setForeground(Color.BLACK);
    		changeBackupPath.setBackground(Color.WHITE);

    		changeMirthDirPath.setForeground(Color.BLACK);
    		changeMirthDirPath.setBackground(Color.WHITE);
    		
    		moreFunctions.setForeground(Color.BLACK);
    		moreFunctions.setBackground(Color.WHITE);
    	}
    	else if(chosenTheme == 6)
    	{
    		//Ravens theme    		
    		logTextArea.setBackground(new java.awt.Color(36, 16, 117));
    		logTextArea.setForeground(Color.WHITE);
    		cmdPWLabel.setForeground(Color.WHITE);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(26, 25, 95));
    		middleButtonPanel.setBackground(new java.awt.Color(26, 25, 95));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(26, 25, 95));
    		bottomButtonPanel.setBackground(new java.awt.Color(26, 25, 95));
    		westPanel.setBackground(new java.awt.Color(26, 25, 95));
    		centerPanel.setBackground(new java.awt.Color(188, 148, 40));
    		imagePanel.setBackground(new java.awt.Color(26, 25, 95));

    		//buttons
    		archiveChannels.setForeground(Color.BLACK);
    		archiveChannels.setBackground(Color.WHITE);

    		fullMirthExport.setForeground(Color.BLACK);
    		fullMirthExport.setBackground(Color.WHITE);

    		checkUsernameButton.setForeground(Color.BLACK);
    		checkUsernameButton.setBackground(new java.awt.Color(188, 148, 40));

    		changeUNandPW.setForeground(Color.BLACK);
    		changeUNandPW.setBackground(new java.awt.Color(188, 148, 40));

    		changeBackupPath.setForeground(Color.WHITE);
    		changeBackupPath.setBackground(Color.BLACK);

    		changeMirthDirPath.setForeground(Color.WHITE);
    		changeMirthDirPath.setBackground(Color.BLACK);
    		
    		moreFunctions.setForeground(Color.WHITE);
    		moreFunctions.setBackground(new java.awt.Color(200, 3, 43));
    	}
    	else if(chosenTheme == 7)
    	{    		
    		//Mint theme    		
    		logTextArea.setBackground(new java.awt.Color(186,255,216));
    		logTextArea.setForeground(Color.BLACK);
    		cmdPWLabel.setForeground(Color.BLACK);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(73,255,152));
    		middleButtonPanel.setBackground(new java.awt.Color(73,255,152));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(73,255,152));
    		bottomButtonPanel.setBackground(new java.awt.Color(73,255,152));
    		westPanel.setBackground(new java.awt.Color(73,255,152));
    		centerPanel.setBackground(new java.awt.Color(73,255,152));
    		imagePanel.setBackground(new java.awt.Color(73,255,152));

    		//buttons
    		archiveChannels.setForeground(Color.BLACK);
    		archiveChannels.setBackground(new java.awt.Color(251,206,168));

    		fullMirthExport.setForeground(Color.BLACK);
    		fullMirthExport.setBackground(new java.awt.Color(255,236,206));

    		checkUsernameButton.setForeground(Color.WHITE);
    		checkUsernameButton.setBackground(new java.awt.Color(133,104,99));

    		changeUNandPW.setForeground(Color.WHITE);
    		changeUNandPW.setBackground(new java.awt.Color(133,104,99));

    		changeBackupPath.setForeground(Color.BLACK);
    		changeBackupPath.setBackground(new java.awt.Color(192,255,215));

    		changeMirthDirPath.setForeground(Color.BLACK);
    		changeMirthDirPath.setBackground(new java.awt.Color(88,189,166));
    		
    		moreFunctions.setForeground(Color.WHITE);
    		moreFunctions.setBackground(new java.awt.Color(255,69,181));
    	}
    	else if(chosenTheme == 8)
    	{    		
    		//GameCube theme    		
    		logTextArea.setBackground(new java.awt.Color(224,170,255));
    		logTextArea.setForeground(Color.BLACK);
    		cmdPWLabel.setForeground(Color.WHITE);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(123,44,191));
    		middleButtonPanel.setBackground(new java.awt.Color(123,44,191));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(123,44,191));
    		bottomButtonPanel.setBackground(new java.awt.Color(123,44,191));
    		westPanel.setBackground(new java.awt.Color(123,44,191));
    		centerPanel.setBackground(new java.awt.Color(90,24,154));
    		imagePanel.setBackground(new java.awt.Color(123,44,191));

    		//buttons
    		archiveChannels.setForeground(Color.BLACK);
    		archiveChannels.setBackground(new java.awt.Color(255, 186, 56));

    		fullMirthExport.setForeground(Color.WHITE);
    		fullMirthExport.setBackground(new java.awt.Color(50, 0, 227));

    		checkUsernameButton.setForeground(Color.BLACK);
    		checkUsernameButton.setBackground(new java.awt.Color(224,224,224));

    		changeUNandPW.setForeground(Color.BLACK);
    		changeUNandPW.setBackground(new java.awt.Color(224,224,224));

    		changeBackupPath.setForeground(Color.BLACK);
    		changeBackupPath.setBackground(new java.awt.Color(56, 255, 80));

    		changeMirthDirPath.setForeground(Color.BLACK);
    		changeMirthDirPath.setBackground(new java.awt.Color(255,68,68));
    		
    		moreFunctions.setForeground(Color.BLACK);
    		moreFunctions.setBackground(new java.awt.Color(255,251,0));
    	}
    	else if(chosenTheme == 9)
    	{    		
    		//LABDAQ theme    		
    		logTextArea.setBackground(new java.awt.Color(132,164,196));
    		logTextArea.setForeground(Color.WHITE);
    		cmdPWLabel.setForeground(Color.WHITE);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(0,57,116));
    		middleButtonPanel.setBackground(new java.awt.Color(0,57,116));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(0,57,116));
    		bottomButtonPanel.setBackground(new java.awt.Color(0,57,116));
    		westPanel.setBackground(new java.awt.Color(0,57,116));
    		centerPanel.setBackground(new java.awt.Color(0,57,116));
    		imagePanel.setBackground(new java.awt.Color(0,57,116));

    		//buttons
    		archiveChannels.setForeground(Color.WHITE);
    		archiveChannels.setBackground(new java.awt.Color(179, 49, 26));

    		fullMirthExport.setForeground(Color.WHITE);
    		fullMirthExport.setBackground(new java.awt.Color(0,120,151));

    		checkUsernameButton.setForeground(Color.WHITE);
    		checkUsernameButton.setBackground(new java.awt.Color(244,145,46));

    		changeUNandPW.setForeground(Color.WHITE);
    		changeUNandPW.setBackground(new java.awt.Color(244,145,46));

    		changeBackupPath.setForeground(Color.WHITE);
    		changeBackupPath.setBackground(new java.awt.Color(104,206,87));

    		changeMirthDirPath.setForeground(Color.WHITE);
    		changeMirthDirPath.setBackground(new java.awt.Color(104,206,87));
    		
    		moreFunctions.setForeground(Color.WHITE);
    		moreFunctions.setBackground(new java.awt.Color(132,128,168));
    	}
    	else if(chosenTheme == 10)
    	{    		
    		//Ember theme    		
    		logTextArea.setBackground(new java.awt.Color(157, 2, 8));
    		logTextArea.setForeground(new java.awt.Color(255, 186, 8));
    		cmdPWLabel.setForeground(Color.WHITE);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(55, 6, 23));
    		middleButtonPanel.setBackground(new java.awt.Color(55, 6, 23));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(55, 6, 23));
    		bottomButtonPanel.setBackground(new java.awt.Color(55, 6, 23));
    		westPanel.setBackground(new java.awt.Color(55, 6, 23));
    		centerPanel.setBackground(new java.awt.Color(232, 93, 4));
    		imagePanel.setBackground(new java.awt.Color(55, 6, 23));

    		//buttons
    		archiveChannels.setForeground(Color.WHITE);
    		archiveChannels.setBackground(new java.awt.Color(106, 4, 15));

    		fullMirthExport.setForeground(Color.WHITE);
    		fullMirthExport.setBackground(new java.awt.Color(157, 2, 8));

    		checkUsernameButton.setForeground(Color.WHITE);
    		checkUsernameButton.setBackground(new java.awt.Color(3, 7, 30));

    		changeUNandPW.setForeground(Color.WHITE);
    		changeUNandPW.setBackground(new java.awt.Color(3, 7, 30));

    		changeBackupPath.setForeground(Color.WHITE);
    		changeBackupPath.setBackground(new java.awt.Color(250, 163, 7));

    		changeMirthDirPath.setForeground(Color.WHITE);
    		changeMirthDirPath.setBackground(new java.awt.Color(244, 140, 6));
    		
    		moreFunctions.setForeground(Color.WHITE);
    		moreFunctions.setBackground(new java.awt.Color(208, 0, 0));
    	}
    	else if(chosenTheme == 11)
    	{    		
    		//Unicorn theme    		
    		logTextArea.setBackground(new java.awt.Color(72, 149, 239));
    		logTextArea.setForeground(Color.BLACK);
    		cmdPWLabel.setForeground(Color.WHITE);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(63, 55, 201));
    		middleButtonPanel.setBackground(new java.awt.Color(63, 55, 201));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(63, 55, 201));
    		bottomButtonPanel.setBackground(new java.awt.Color(63, 55, 201));
    		westPanel.setBackground(new java.awt.Color(63, 55, 201));
    		centerPanel.setBackground(new java.awt.Color(181, 23, 158));
    		imagePanel.setBackground(new java.awt.Color(63, 55, 201));

    		//buttons
    		archiveChannels.setForeground(Color.WHITE);
    		archiveChannels.setBackground(new java.awt.Color(72, 12, 168));

    		fullMirthExport.setForeground(Color.WHITE);
    		fullMirthExport.setBackground(new java.awt.Color(181, 23, 158));

    		checkUsernameButton.setForeground(Color.WHITE);
    		checkUsernameButton.setBackground(new java.awt.Color(114, 9, 183));

    		changeUNandPW.setForeground(Color.WHITE);
    		changeUNandPW.setBackground(new java.awt.Color(114, 9, 183));

    		changeBackupPath.setForeground(Color.WHITE);
    		changeBackupPath.setBackground(new java.awt.Color(67, 97, 238));

    		changeMirthDirPath.setForeground(Color.BLACK);
    		changeMirthDirPath.setBackground(new java.awt.Color(76, 201, 240));
    		
    		moreFunctions.setForeground(Color.WHITE);
    		moreFunctions.setBackground(new java.awt.Color(247, 37, 133));
    	}
    	else if(chosenTheme == 12)
    	{    		
    		//Shelby theme    		
    		logTextArea.setBackground(new java.awt.Color(230, 230, 230));
    		logTextArea.setForeground(Color.BLACK);
    		cmdPWLabel.setForeground(Color.BLACK);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(244, 255, 255));
    		middleButtonPanel.setBackground(new java.awt.Color(244, 255, 255));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(244, 255, 255));
    		bottomButtonPanel.setBackground(new java.awt.Color(244, 255, 255));
    		westPanel.setBackground(new java.awt.Color(244, 255, 255));
    		centerPanel.setBackground(new java.awt.Color(244, 255, 255));
    		imagePanel.setBackground(new java.awt.Color(244, 255, 255));

    		//buttons
    		archiveChannels.setForeground(Color.WHITE);
    		archiveChannels.setBackground(new java.awt.Color(214, 27, 27));

    		fullMirthExport.setForeground(Color.WHITE);
    		fullMirthExport.setBackground(new java.awt.Color(182, 0, 0));

    		checkUsernameButton.setForeground(Color.BLACK);
    		checkUsernameButton.setBackground(new java.awt.Color(255, 93, 93));

    		changeUNandPW.setForeground(Color.BLACK);
    		changeUNandPW.setBackground(new java.awt.Color(255, 93, 93));

    		changeBackupPath.setForeground(Color.WHITE);
    		changeBackupPath.setBackground(new java.awt.Color(142, 4, 4));

    		changeMirthDirPath.setForeground(Color.WHITE);
    		changeMirthDirPath.setBackground(new java.awt.Color(142, 4, 4));
    		
    		moreFunctions.setForeground(Color.WHITE);
    		moreFunctions.setBackground(new java.awt.Color(255, 25, 25));
    	}
    	else if(chosenTheme == 13)
    	{    		
    		//Pub theme    		
    		logTextArea.setBackground(new java.awt.Color(221,208,157));
    		logTextArea.setForeground(new java.awt.Color(101,89,71));
    		cmdPWLabel.setForeground(Color.WHITE);
    		
    		//background portions
    		topButtonPanel.setBackground(new java.awt.Color(101,89,71));
    		middleButtonPanel.setBackground(new java.awt.Color(101,89,71));
    		bottomMidButtonsPanel.setBackground(new java.awt.Color(101,89,71));
    		bottomButtonPanel.setBackground(new java.awt.Color(101,89,71));
    		westPanel.setBackground(new java.awt.Color(101,89,71));
    		centerPanel.setBackground(new java.awt.Color(186,155,123));
    		imagePanel.setBackground(new java.awt.Color(101,89,71));

    		//buttons
    		archiveChannels.setForeground(Color.WHITE);
    		archiveChannels.setBackground(new java.awt.Color(4,75,32));

    		fullMirthExport.setForeground(Color.BLACK);
    		fullMirthExport.setBackground(new java.awt.Color(221,208,157));

    		checkUsernameButton.setForeground(Color.BLACK);
    		checkUsernameButton.setBackground(new java.awt.Color(130,154,132));

    		changeUNandPW.setForeground(Color.BLACK);
    		changeUNandPW.setBackground(new java.awt.Color(130,154,132));

    		changeBackupPath.setForeground(Color.BLACK);
    		changeBackupPath.setBackground(new java.awt.Color(191,163,163));

    		changeMirthDirPath.setForeground(Color.BLACK);
    		changeMirthDirPath.setBackground(new java.awt.Color(191,163,163));
    		
    		moreFunctions.setForeground(Color.BLACK);
    		moreFunctions.setBackground(new java.awt.Color(249,138,0));
    	}
    	return "theme changed";
    }
    
    //private static String killConnection(String host) 
    static String killConnection(String host)
    {
        try 
        {
            DriverManager.getConnection(host + ";shutdown=true");
        } 
        catch (SQLException e) 
        {
            if (e.getMessage().contains("shutdown")) 
            {
                //logCommands.exportToLog("Database connection shut down.");
                logCommands.exportToLog("MCC's Connection to the Mirth Database was Shut Down Successfully.");
            } 
            else 
            {
                e.printStackTrace();
                logCommands.exportToLog("Could not shutdown database.");
            }
            return "connection kill failed";
        }
        //logCommands.exportToLog("Database shut down successfully.");
        logCommands.exportToLog("MCC's Connection to the Mirth Database was shut down successfully.");
        return "connection killed";
    }
    
    //added in 2.2.7 to reformat the MORE FUNCTIONS menu
    private static class moreActionsCall implements ActionListener 
    {
        @Override
        public void actionPerformed(ActionEvent e) 
        {
            int selection = showGroupedMoreActionsDialog();
            String serviceState = Main.checkMirthService();

            if (selection == 1) 
            {
            	Object[] secondOptions = { "CONTINUE", "CANCEL" };
                int repairChoice = JOptionPane.showOptionDialog(labelVersion, "This command will:\n1. Rename the current 'log' folder in the database\n2. Create a new 'log' folder\n3. Copy all files from the old 'log' folder to the new one\n\nNOTE:\n-Ensure you have ran MCC.jar as admin via the batch file\n-Run only if backups are not generating", "REPAIR DATABASE?", 0, 2, null, secondOptions, secondOptions[1]);
                if (repairChoice < 0 || repairChoice == 1)
                {
                	logCommands.exportToLog("REPAIR CANCELLED. No action was taken");
                }
                else if (repairChoice == 0)
                {
                	//added in 2.2.3
                	boolean changedDirCheck = Main.changedDirTF();
                	if(changedDirCheck == true)
                	{
                		logCommands.exportToLog("Repair confirmed. Running...");
                    	String logPath = Main.returnHost().replace("jdbc:derby:", "").replace(";", "")+"\\log";
                    	System.out.println("DB log To Repair: " + logPath);
                    	logCommands.exportDevLogItem("DB log To Repair: " + logPath);
                    	
                    	Main.repairDatabaseLog(logPath);     
                	}
                	else
                	{
                		if(serviceState == "STOPPED")
                    	{
                    		logCommands.exportToLog("Repair confirmed. Running...");
                        	String logPath = Main.returnHost().replace("jdbc:derby:", "").replace(";", "")+"\\log";
                        	System.out.println("DB log To Repair: " + logPath);
                        	logCommands.exportDevLogItem("DB log To Repair: " + logPath);
                        	
                        	Main.repairDatabaseLog(logPath);                    	
                    	}
                        else if(serviceState == "STARTED")
                    	{
                    		logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
                    		JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue");
                    	}
                    	else
                    	{
                    		logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
                    	}  
                	}           	
                }
            } 
            else if (selection == 2)
            {
            	//Mirth blowout added in 2.2.7
            	System.out.println("Doing a blowout");
            	if(backupRunForBlowout == false)
            	{
            		System.out.println("Full backup wasn't taken. Popup displayed");
            		JOptionPane.showMessageDialog(labelVersion, "WARNING! READ BEFORE PROCEEDING!\n\nA Full Configuration Export must be ran before blowing out\na Mirth database. Please use the \"EXPORT MIRTH CONFIG\"\nbutton to take a backup.\n\nRun this command again afterwards for further options.\n", "BACKUP REQUIRED BEFORE BLOWOUT", JOptionPane.ERROR_MESSAGE);
            		logCommands.exportToLog("A full Mirth Configuration export must be taken before a blowout can be performed.");
            		logCommands.exportToLog("Please take a backup before proceeding, then run the command again.");
            	}
            	else
            	{
            		String host = Main.returnHost();
            		//gets size of the appdata and MirthDB folder
            		File directory = new File(host.replace("jdbc:derby:", "").replace("\\mirthdb;", ""));
            		long appdataSize = SQLCommand.getFolderSize(directory);
            		String sizePreBlowout = appdataSize/1000.0 + "kb / " + appdataSize/1000000.0 + "mb / " + appdataSize/1000000000.0 + "gb";            		
            		
            		Object[] secondOptions = { "CONTINUE", "CANCEL" };
                    int blowoutChoice = JOptionPane.showOptionDialog(labelVersion, "READ BEFORE PROCEEDING!\nYou are about to perform a Mirth blowout.\n\nThe following will occur:\n1. MCC queries the database for the 'D_MCx' tables (where messages are stored)\n2. Stores the names of the active tables\n3. Calls a SYSC_UTIL function to compress each table\n\nNOTES:\n-Ensure you have ran MCC.jar as admin via the batch file\n-The blowout can take 3+ minutes depending on DB size and hardware\n\nMirth Database Size PRE Blowout:\n" + sizePreBlowout + "\n", "PERFORM MIRTH BLOWOUT?", JOptionPane.WARNING_MESSAGE, 2, null, secondOptions, secondOptions[1]);
                    if (blowoutChoice < 0 || blowoutChoice == 1)
                    {
                    	logCommands.exportToLog("MIRTH BLOWOUT CANCELLED. No action was taken");
                    }
                    else if (blowoutChoice == 0)
                    {
                    	//added in 2.2.3
                    	boolean changedDirCheck = Main.changedDirTF();
                    	if(changedDirCheck == true)
                    	{
                    		logCommands.exportToLog("Blowout confirmed. Running...");
                    		SQLCommand.channelsForCompression(host);
                    		
                    		int callThis = SQLCommand.numberOfChannelsToCompress();
                    		for (int call=0;call<callThis;call++)
                    		{
                    			SQLCommand.compressCurrentTable(SQLCommand.nameOfCurrentTable(call), host);
                    			System.out.println(SQLCommand.nameOfCurrentTable(call));
                    			logCommands.exportDevLogItem("Attempting to compress table " + SQLCommand.nameOfCurrentTable(call));
                    		}
                    		
                    		long postAppdataSize = SQLCommand.getFolderSize(directory);
                    		String sizePostBlowout = postAppdataSize/1000.0 + "kb / " + postAppdataSize/1000000.0 + "mb / " + postAppdataSize/1000000000.0 + "gb";
                    		killConnection(host);
                    		
                    		JOptionPane.showMessageDialog(labelVersion, "MIRTH BLOWOUT RESULTS:\n=======================\n\n" + "Mirth DB Size PRE Blowout:\n" + sizePreBlowout + "\n\nMirth DB Size POST Blowout:\n" + sizePostBlowout);
                    		logCommands.exportToLog("PRE BLOWOUT: " + sizePreBlowout);
                    		logCommands.exportToLog("POST BLOWOUT: " + sizePostBlowout);
                    	}
                    	else
                    	{
                    		if(serviceState == "STOPPED")
                        	{
                        		logCommands.exportToLog("Blowout confirmed. Running...");
                        		SQLCommand.channelsForCompression(host);
                        		
                        		int callThis = SQLCommand.numberOfChannelsToCompress();
                        		for (int call=0;call<callThis;call++)
                        		{
                        			SQLCommand.compressCurrentTable(SQLCommand.nameOfCurrentTable(call), host);
                        			System.out.println(SQLCommand.nameOfCurrentTable(call));
                        			logCommands.exportDevLogItem("Attempting to compress table " + SQLCommand.nameOfCurrentTable(call));
                        		}
                        		
                        		long postAppdataSize = SQLCommand.getFolderSize(directory);
                        		String sizePostBlowout = postAppdataSize/1000.0 + "kb / " + postAppdataSize/1000000.0 + "mb / " + postAppdataSize/1000000000.0 + "gb";
                        		System.out.println(sizePostBlowout);
                        		killConnection(host);
                        		
                        		JOptionPane.showMessageDialog(labelVersion, "MIRTH BLOWOUT RESULTS:\n=======================\n\n" + "Mirth DB Size PRE Blowout:\n" + sizePreBlowout + "\n\nMirth DB Size POST Blowout:\n" + sizePostBlowout);
                        		logCommands.exportToLog("PRE BLOWOUT: " + sizePreBlowout);
                        		logCommands.exportToLog("POST BLOWOUT: " + sizePostBlowout);
                        		
                        	}
                            else if(serviceState == "STARTED")
                        	{
                        		logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
                        		JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue");
                        	}
                        	else
                        	{
                        		logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
                        	}  
                    	}           	
                    }
            	}
            }
            else if (selection == 3) 
            {
            	logCommands.exportToLog("Running information query against Mirth database. Please wait...");
            	String host = Main.returnHost();
            	String dbInfoText = SQLCommand.databaseInformationCall(host);
            	
            	JTextArea mirthDBOutput = new JTextArea(dbInfoText);
            	mirthDBOutput.setEditable(false);
            	mirthDBOutput.setLineWrap(true);
            	mirthDBOutput.setWrapStyleWord(true);

                JScrollPane scrollPane = new JScrollPane(mirthDBOutput);
                scrollPane.setPreferredSize(new Dimension(600, 250));
                
                logCommands.exportToLog("QUERY COMPLETE. Please view the popup window");
            	JOptionPane.showMessageDialog(labelVersion, scrollPane, "Mirth-Derby Database Information:", JOptionPane.PLAIN_MESSAGE);
            } 
            else if (selection == 4) 
            {
            	//Added in 2.2.8
            	applicationWindow mainMCC = (applicationWindow) javax.swing.SwingUtilities.getWindowAncestor(labelVersion);
            	if (mainMCC == null) 
            	{
            	    mainMCC = (applicationWindow) javax.swing.JFrame.getFrames()[0];
            	}
            	
            	//added in 2.2.5
            	Object[] secondOptions = { "SEARCH CHANNELS", "CUSTOM SQL QUERY", "CANCEL" };
                int sqlChoice = JOptionPane.showOptionDialog(labelVersion, "Functionality to run SQL Queries against the \nMirth database. Useful for:\n1. Viewing messages when the GUI is down\n2. Gathering specific information from tables\n3. Viewing raw data", "LAUNCH SEARCH?", 0, 2, null, secondOptions, secondOptions[1]);
                System.out.println("SQL Search Choice: " + sqlChoice);
                logCommands.exportDevLogItem("SQL Search Choice: " + sqlChoice);
                if (sqlChoice < 0 || sqlChoice == 2)
                {
                	logCommands.exportToLog("SQL SEARCH CANCELLED. No action was taken");
                }
                else if (sqlChoice == 0)
                {
                	boolean changedDirCheck = Main.changedDirTF();
                	
                	if(changedDirCheck == true)
                	{
                		new SQLSearch(mainMCC, 0);   
                	}
                	else
                	{
                		if(serviceState == "STOPPED")
                    	{
                			if(Main.getWindowStatus() == false)
                			{
                				logCommands.exportToLog("Channel Message Search enabled. Running...");
                			}
                    		
                    		new SQLSearch(mainMCC, 0);
                        	                    	
                    	}
                        else if(serviceState == "STARTED")
                    	{
                    		logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
                    		JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue");
                    	}
                    	else
                    	{
                    		logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
                    	}  
                	} 
                }
                else if (sqlChoice == 1)
                {                	
                	boolean changedDirCheck = Main.changedDirTF();
                	if(changedDirCheck == true)
                	{
                		new SQLSearch(mainMCC, 1);   
                	}
                	else
                	{
                		if(serviceState == "STOPPED")
                    	{
                			if(Main.getWindowStatus() == false)
                			{
                				logCommands.exportToLog("SQL Search enabled. Running...");
                			}                    		
                    		new SQLSearch(mainMCC, 1);
                        	                    	
                    	}
                        else if(serviceState == "STARTED")
                    	{
                    		logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
                    		JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue");
                    	}
                    	else
                    	{
                    		logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
                    	}  
                	} 
                }
            } 
            else if (selection == 5) 
            {
            	Object[] secondOptions = { "ON", "OFF" };
                int sftpChoice = JOptionPane.showOptionDialog(labelVersion, "By default, if an SFTP connected channel is detected\nthe SFTP Restart channel will be added to\nthe full config and channel exports.\n\nTurn SFTP Restart channel generation On/Off?", "TOGGLE SFTP CHANNEL GENERATION?", 0, 2, null, secondOptions, secondOptions[1]);
                if (sftpChoice == 1)
                {
                	logCommands.exportToLog("SFTP Restart Channel generation DISABLED");
                	channelExport.setSFTPGeneration(false);
                	sftpGenStatus = false;
                	writeConfigFile();
                }
                else if (sftpChoice == 0)
                {
                	logCommands.exportToLog("SFTP Restart Channel generation ENABLED");
                	channelExport.setSFTPGeneration(true);
                	sftpGenStatus = true;
                	writeConfigFile();
                }
                else
                {
                	logCommands.exportToLog("NO DECISION MADE FOR SFTP RESTART CHANNEL GENERATION");
                	String genAction = "";
                	if(channelExport.allowSFTPGeneration() == true)
                	{
                		genAction = "ENABLED";
                	}
                	else
                	{
                		genAction = "DISABLED";
                	}
                	logCommands.exportToLog("Generation action currently set to: " + genAction);
                }
            } 
            else if (selection == 6) 
            {
            	Object[] secondOptions = { "ENABLE", "DISABLE" };
                int channelGenChoice = JOptionPane.showOptionDialog(labelVersion, "Mirth version 3.5 added a separate table containing pruning, enabled, and disabled\ninformation. In previous versions, that information was stored in the CHANNEL table.\nMCC generates backups differently for Mirth version <3.5.\n\nSelecting 'ENABLE' will forcefully use the newer channel generation\nfor the full and channel backups.\nSelecting 'DISABLE' will use the appropriate generation logic\nfor the Mirth version that's detected.\n\nNOTE: Use only if channel or full generation fails on Mirth versions <=3.5\naka: channel/full backup folder is empty, XML files don't open properly, etc.", "ENABLE NEW CHANNEL GENERATION?", 0, 2, null, secondOptions, secondOptions[1]);
                if (channelGenChoice == 1)
                {
                	logCommands.exportToLog("NEW (Mirth Version >3.5) Generation: DISABLED");
                	channelExport.setForceNewChannelGeneration(false);
                }
                else if (channelGenChoice == 0)
                {
                	logCommands.exportToLog("NEW (Mirth Version >3.5) Generation: ENABLED");
                	channelExport.setForceNewChannelGeneration(true);
                }
                else if(channelGenChoice < 0)
                {
                	logCommands.exportToLog("CHANNEL GENERATION CHOICE: No action taken");
                }
            } 
            else if (selection == 7) 
            {
            	//added in 2.2.5
            	Object[] secondOptions = { "CONTINUE", "CANCEL" };
                int repairChoice = JOptionPane.showOptionDialog(labelVersion, "Useful to run when you're unable to run the Mirth Admin Launcher.\nOften required when getting 'payload retrieval' errors.\n\nThis command will rename the current 'keystore.jks' file in the appdata folder.\nRestart the service to create a new 'keystore.jks' file\n\nNOTE: Ensure you have ran MCC.jar as admin via the batch file", "REPAIR KEYSTORE?", 0, 2, null, secondOptions, secondOptions[1]);
                if (repairChoice < 0 || repairChoice == 1)
                {
                	logCommands.exportToLog("KEYSTORE REPAIR CANCELLED. No action was taken");
                }
                else if (repairChoice == 0)
                {
                	//added in 2.2.3
                	boolean changedDirCheck = Main.changedDirTF();
                	if(changedDirCheck == true)
                	{
                		logCommands.exportToLog("Keystore repair confirmed. Running...");
                		String appdataPath = Main.returnHost().replace("jdbc:derby:", "").replace(";", "").replace("mirthdb", "");
                    	System.out.println("DB log To Repair: " + appdataPath);
                    	logCommands.exportDevLogItem("DB log To Repair: " + appdataPath);
                    	
                    	Main.repairKeystoreFile(appdataPath);     
                	}
                	else
                	{
                		if(serviceState == "STOPPED")
                    	{
                    		logCommands.exportToLog("Keystore repair confirmed. Running...");
                        	String appdataPath = Main.returnHost().replace("jdbc:derby:", "").replace(";", "").replace("mirthdb", "");
                        	File keystoreFile = new File(appdataPath + "\\keystore.jks");
                        	if(keystoreFile.exists())
                        	{
                        		System.out.println("Keystore File Detected");
                        		System.out.println("Keystore To Repair: " + appdataPath + "keystore.jks");
                        		logCommands.exportDevLogItem("Keystore File Detected");
                        		logCommands.exportDevLogItem("Keystore To Repair: " + appdataPath + "keystore.jks");
                        		Main.repairKeystoreFile(appdataPath);
                        	}   
                        	else
                        	{
                        		logCommands.exportToLog("Either the 'appdata' folder or the 'keystore.jks' file was not detected. No action performed");
                        	}
                        	                    	
                    	}
                        else if(serviceState == "STARTED")
                    	{
                    		logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
                    		JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue");
                    	}
                    	else
                    	{
                    		logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
                    	}  
                	} 
                }
            } 
            else if(selection == 8)
            {
            	Object[] secondOptions = { "ON", "OFF" };
                int autoBackupChoice = JOptionPane.showOptionDialog(labelVersion, "By default, if the 'MCC- Backup Channel' is\nnot present in the Mirth database, it will\nbe added to the full config and channel exports.\n\nTurn 'MCC- Backup Channel' generation On/Off?", "TOGGLE AUTO BACKUP CHANNEL GENERATION?", 0, 2, null, secondOptions, secondOptions[1]);
                if (autoBackupChoice == 1)
                {
                	logCommands.exportToLog("MCC- Backup Channel generation DISABLED");
                	channelExport.setAutoBackupChannelGeneration(false);
                	mccBackupGenStatus = false;
                	writeConfigFile();
                }
                else if (autoBackupChoice == 0)
                {
                	logCommands.exportToLog("MCC- Backup Channel generation ENABLED");
                	channelExport.setAutoBackupChannelGeneration(true);
                	mccBackupGenStatus = true;
                	writeConfigFile();
                }
                else
                {
                	logCommands.exportToLog("NO DECISION MADE FOR AUTO BACKUP CHANNEL GENERATION");
                	String genAction = "";
                	if(channelExport.allowAutoBackupChannelGeneration() == true)
                	{
                		genAction = "ENABLED";
                	}
                	else
                	{
                		genAction = "DISABLED";
                	}
                	logCommands.exportToLog("Generation action currently set to: " + genAction);
                }
            }
            else if(selection == 9)
            {
            	//added in 2.2.9 to set Mirth memory
            	Boolean foundMemoryFile = false;
            	Boolean cancelledFirstMenu = false;
            	Object[] secondOptions = { "CONTINUE", "CANCEL" };
                int repairChoice = JOptionPane.showOptionDialog(labelVersion, "By default, Mirth database max memory is set to only\n256mbs when Mirth is freshly installed. This\nis often not enough memory. Use this option to\nincrease/decrease the Mirth database's memory\n\nNOTE: Ensure you have ran MCC.jar as admin via the batch file", "UPDATE MIRTH DB MEMORY?", 0, 2, null, secondOptions, secondOptions[1]);
                if (repairChoice < 0 || repairChoice == 1)
                {
                	logCommands.exportToLog("MIRTH DATABASE MEMORY CHANGES CANCELLED. No action was taken");
                	cancelledFirstMenu = true;
                }
                else if (repairChoice == 0)
                {
                	boolean changedDirCheck = Main.changedDirTF();
                	if(changedDirCheck == true)
                	{
                		foundMemoryFile = Main.detectedMirthMemoryFile();     
                	}
                	else
                	{
                		if(serviceState == "STOPPED")
                    	{
                			foundMemoryFile = Main.detectedMirthMemoryFile();  
                    	}
                        else if(serviceState == "STARTED")
                    	{
                    		logCommands.exportToLog("Mirth Service is not stopped. Please stop the service to continue");
                    		JOptionPane.showMessageDialog(labelVersion, "Mirth Service is not stopped.\nPlease stop the service to continue");
                    	}
                    	else
                    	{
                    		logCommands.exportToLog("Mirth Service error encountered. Please ensure the service is installed");
                    	}  
                	} 
                }
                
                if(foundMemoryFile == true)
                {
                	String currentMem = Main.readCurrentMirthMemory();
                	logCommands.exportToLog("'mcservice.vmoptions' file detected");
                	Object[] memOptions = { "256mb", "512mb", "1024mb (1gb)", "2048mb (2gb)", "CANCEL" };
                    int memChosen = JOptionPane.showOptionDialog(labelVersion, "CURRENT MIRTH DB MEMORY: " + currentMem + "b\nPlease select the new memory from the following options:\n\nNOTE: Review the computer's available memory before selecting!\n             Anything over 1gb is likely unnecessary.", "SELECT MIRTH MEMORY", 0, 2, null, memOptions, memOptions[1]);
                    if (memChosen < 0 || memChosen == 4)
                    {
                    	logCommands.exportToLog("MIRTH DATABASE MEMORY CHANGES CANCELLED. No action was taken");
                    }
                    else if (memChosen >= 0 && memChosen < 4)
                    {
                    	String[] memoryToSet = {"256", "512", "1024", "2048"};
                    	Main.updateMirthMemory(memoryToSet[memChosen]);
                    }
                }
                else
                {
                	if(!cancelledFirstMenu == true)
                	{
                		logCommands.exportToLog("'mcservice.vmoptions' not found. Unable to update the Mirth database memory");
                	}                	
                }
            }
            else if(selection == 10)
            {
            	logCommands.exportToLog("Running information query active Mirth channels. Please wait...");
            	String host = Main.returnHost();
            	String SFTPInformation = SQLCommand.SFTPCredGrabber(host);
            	
            	if(SFTPInformation.equals("DISPLAYNOTHING"))
            	{
            		SFTPInformation = "No active channels with SFTP connections detected.";
            	}
            	else
            	{
            		//exports to devLog if command was ran and query returned information
                	String[] splitReturn = SFTPInformation.split("\n");
                	for(int c=0;c<splitReturn.length;c++)
                	{
                		logCommands.exportDevLogItem(splitReturn[c].toString());
                	}
            	}    
            	
            	JTextArea sftpInformationWindow = new JTextArea(SFTPInformation);
            	sftpInformationWindow.setEditable(false);
            	sftpInformationWindow.setLineWrap(true);
            	sftpInformationWindow.setWrapStyleWord(true);

                JScrollPane scrollPane = new JScrollPane(sftpInformationWindow);
                scrollPane.setPreferredSize(new Dimension(600, 250));
                
                logCommands.exportToLog("QUERY COMPLETE. Please view the popup window");
            	JOptionPane.showMessageDialog(labelVersion, scrollPane, "SFTP Credential Information:", JOptionPane.PLAIN_MESSAGE);
            }
            else 
            {
                //Cancel was pressed
            	logCommands.exportToLog("No additional function chosen");
            }
        }
    }
    
    //added in 2.2.7 to reformat the MORE FUNCTIONS menu
    private static int showGroupedMoreActionsDialog() 
    {
        java.awt.Window parent = javax.swing.SwingUtilities.getWindowAncestor(labelVersion);
        final JDialog dialog = new JDialog(parent, "MORE FEATURES", JDialog.ModalityType.APPLICATION_MODAL);

        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));

        //Database Functions
        JLabel dbHeader = new JLabel("Database Functions:");
        dbHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(dbHeader);

        JPanel dbPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dbPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btn1 = new JButton("REPAIR CORRUPT DB");
        btn1.setForeground(Color.BLACK);
        btn1.setBackground(new java.awt.Color(255, 140, 168));
        JButton btn2 = new JButton("MIRTH BLOWOUT");
        btn2.setForeground(Color.BLACK);
        btn2.setBackground(new java.awt.Color(235, 140, 255));
        JButton btn3 = new JButton("DATABASE OVERVIEW");
        btn3.setForeground(Color.BLACK);
        btn3.setBackground(new java.awt.Color(140, 221, 255));
        JButton btn4 = new JButton("SQL SEARCH");
        btn4.setForeground(Color.BLACK);
        btn4.setBackground(new java.awt.Color(140, 221, 255));
        dbPanel.add(btn1);
        dbPanel.add(btn2);
        dbPanel.add(btn3);
        dbPanel.add(btn4);
        mainPanel.add(dbPanel);

        mainPanel.add(Box.createVerticalStrut(10));

        //Generation Settings
        JLabel genHeader = new JLabel("Generation Settings:");
        genHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(genHeader);
        JPanel genPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        genPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btn5 = new JButton("TOGGLE SFTP ON/OFF");
        btn5.setForeground(Color.BLACK);
        btn5.setBackground(new java.awt.Color(140, 255, 187));
        JButton btn6 = new JButton("FORCE NEW CHANNEL GEN");
        btn6.setForeground(Color.BLACK);
        btn6.setBackground(new java.awt.Color(140, 255, 187));
        JButton btn8 = new JButton("TOGGLE AUTO-BACKUP GEN");
        btn8.setForeground(Color.BLACK);
        btn8.setBackground(new java.awt.Color(140, 255, 187));
        genPanel.add(btn5);
        genPanel.add(btn6);
        genPanel.add(btn8);
        mainPanel.add(genPanel);

        mainPanel.add(Box.createVerticalStrut(10));

        //Other
        JLabel otherHeader = new JLabel("Other:");
        otherHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(otherHeader);

        JPanel otherPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        otherPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btn7 = new JButton("REPAIR KEYSTORE");
        btn7.setForeground(Color.BLACK);
        btn7.setBackground(new java.awt.Color(255, 194, 140));
        JButton btn9 = new JButton("SET MIRTH MEMORY");
        btn9.setForeground(Color.BLACK);
        btn9.setBackground(new java.awt.Color(188,148,255));
        JButton btn10 = new JButton("SFTP INFO");
        btn10.setForeground(Color.BLACK);
        btn10.setBackground(new java.awt.Color(255, 130, 232));
        otherPanel.add(btn7);
        otherPanel.add(btn9);
        otherPanel.add(btn10);
        mainPanel.add(otherPanel);

        mainPanel.add(Box.createVerticalStrut(10));

        //Cancel button at bottom
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setForeground(new java.awt.Color(240,40,40));
        btnCancel.setBackground(new java.awt.Color(255, 238, 238));
        bottomPanel.add(btnCancel);
        mainPanel.add(bottomPanel);

        dialog.getContentPane().add(mainPanel);
        dialog.pack();
        
        if (parent != null) 
        {
            dialog.setLocationRelativeTo(parent);
        } 
        else 
        {
            dialog.setLocationRelativeTo(null);
        }

        final int[] result = { -1 };

        ActionListener al = ev -> {
            Object src = ev.getSource();
            if (src == btn1) result[0] = 1;
            else if (src == btn2) result[0] = 2;
            else if (src == btn3) result[0] = 3;
            else if (src == btn4) result[0] = 4;
            else if (src == btn5) result[0] = 5;
            else if (src == btn6) result[0] = 6;
            else if (src == btn7) result[0] = 7;
            else if (src == btn8) result[0] = 8;
            else if (src == btn9) result[0] = 9;
            else if (src == btn10) result[0] = 10;
            else if (src == btnCancel) result[0] = -1;
            dialog.dispose();
        };

        btn1.addActionListener(al);
        btn2.addActionListener(al);
        btn3.addActionListener(al);
        btn4.addActionListener(al);
        btn5.addActionListener(al);
        btn6.addActionListener(al);
        btn7.addActionListener(al);
        btn8.addActionListener(al);
        btn9.addActionListener(al);
        btn10.addActionListener(al);
        btnCancel.addActionListener(al);

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);

        return result[0];
    }
    
    //added in 2.2.10 to reformat the Themes menu
    private static int showThemeMenu() 
    {
    	java.awt.Window parent = javax.swing.SwingUtilities.getWindowAncestor(labelVersion);
        final JDialog dialog = new JDialog(parent, "THEMES", JDialog.ModalityType.APPLICATION_MODAL);

        JPanel mainPanel = new JPanel();
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
    	
        //First Row
        JLabel dbHeader = new JLabel("Themes:");
        dbHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        mainPanel.add(dbHeader);

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btn1 = new JButton("Original");
        btn1.setForeground(Color.BLACK);
        btn1.setBackground(new java.awt.Color(214, 216, 233));
        JButton btn2 = new JButton("Dark");
        btn2.setForeground(Color.WHITE);
        btn2.setBackground(new java.awt.Color(23, 21, 59));
        JButton btn3 = new JButton("Light");
        btn3.setForeground(Color.BLACK);
        btn3.setBackground(new java.awt.Color(255, 247, 241));
        JButton btn4 = new JButton("Ocean");
        btn4.setForeground(Color.BLACK);
        btn4.setBackground(new java.awt.Color(152, 210, 192));
        JButton btn13 = new JButton("Shelby");
        btn13.setForeground(new java.awt.Color(255, 25, 25));
        btn13.setBackground(new java.awt.Color(244, 255, 255));
        row1.add(btn1);
        row1.add(btn2);
        row1.add(btn3);
        row1.add(btn4);
        row1.add(btn13);
        mainPanel.add(row1);

        mainPanel.add(Box.createVerticalStrut(10));

        //Second Row
        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btn5 = new JButton("Bad lands");
        btn5.setForeground(Color.WHITE);
        btn5.setBackground(new java.awt.Color(171, 68, 89));
        JButton btn6 = new JButton("Merby");
        btn6.setForeground(Color.WHITE);
        btn6.setBackground(new java.awt.Color(0, 51, 102));
        JButton btn7 = new JButton("Ravens");
        btn7.setForeground(new java.awt.Color(188, 148, 40));
        btn7.setBackground(new java.awt.Color(36, 16, 117));
        JButton btn8 = new JButton("Mint");
        btn8.setForeground(Color.BLACK);
        btn8.setBackground(new java.awt.Color(73,255,152));
        JButton btn14 = new JButton("Pub");
        btn14.setForeground(Color.WHITE);
        btn14.setBackground(new java.awt.Color(101,89,71));
        row2.add(btn5);
        row2.add(btn6);
        row2.add(btn7);
        row2.add(btn8);
        row2.add(btn14);
        mainPanel.add(row2);

        mainPanel.add(Box.createVerticalStrut(10));

        //Third Row
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row3.setAlignmentX(Component.LEFT_ALIGNMENT);        
        JButton btn9 = new JButton("GameCube");
        btn9.setForeground(Color.WHITE);
        btn9.setBackground(new java.awt.Color(123,44,191));
        JButton btn10 = new JButton("LABDAQ");
        btn10.setForeground(new java.awt.Color(244,145,46));
        btn10.setBackground(new java.awt.Color(0, 57, 116));
        JButton btn11 = new JButton("Ember");
        btn11.setForeground(new java.awt.Color(255, 186, 8));
        btn11.setBackground(new java.awt.Color(157, 2, 8));
        JButton btn12 = new JButton("Unicorn");
        btn12.setForeground(new java.awt.Color(247, 37, 133));
        btn12.setBackground(new java.awt.Color(76, 201, 240));
        row3.add(btn9);
        row3.add(btn10);
        row3.add(btn11);
        row3.add(btn12);
        mainPanel.add(row3);

        mainPanel.add(Box.createVerticalStrut(10));

        //Cancel button at bottom
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnCancel = new JButton("Cancel");
        btnCancel.setForeground(new java.awt.Color(240,40,40));
        btnCancel.setBackground(new java.awt.Color(255, 238, 238));
        bottomPanel.add(btnCancel);
        mainPanel.add(bottomPanel);
        
        dialog.getContentPane().add(mainPanel);
        dialog.pack();
        
        if (parent != null) 
        {
            dialog.setLocationRelativeTo(parent);
        } 
        else 
        {
            dialog.setLocationRelativeTo(null);
        }
        
        final int[] result = { -1 };

        ActionListener al = ev -> {
            Object src = ev.getSource();
            if (src == btn1) result[0] = 1;
            else if (src == btn2) result[0] = 2;
            else if (src == btn3) result[0] = 3;
            else if (src == btn4) result[0] = 4;
            else if (src == btn5) result[0] = 5;
            else if (src == btn6) result[0] = 6;
            else if (src == btn7) result[0] = 7;
            else if (src == btn8) result[0] = 8;
            else if (src == btn9) result[0] = 9;
            else if (src == btn10) result[0] = 10;
            else if (src == btn11) result[0] = 11;
            else if (src == btn12) result[0] = 12;
            else if (src == btn13) result[0] = 13;
            else if (src == btn14) result[0] = 14;
            else if (src == btnCancel) result[0] = -1;
            dialog.dispose();
        };
        
        btn1.addActionListener(al);
        btn2.addActionListener(al);
        btn3.addActionListener(al);
        btn4.addActionListener(al);
        btn5.addActionListener(al);
        btn6.addActionListener(al);
        btn7.addActionListener(al);
        btn8.addActionListener(al);
        btn9.addActionListener(al);
        btn10.addActionListener(al);
        btn11.addActionListener(al);
        btn12.addActionListener(al);
        btn13.addActionListener(al);
        btn14.addActionListener(al);
        btnCancel.addActionListener(al);

        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setVisible(true);
        
        System.out.println("RESULT: " + result[0]);
        
        if(result[0] > 0)
        {
        	int themeInt = result[0]-1;
        	String[] themes = {"ORIGINAL", "DARK", "LIGHT", "OCEAN", "BAD LANDS", "MERBY", "RAVENS", "MINT", "GAMECUBE", "LABDAQ", "EMBER", "UNICORN", "SHELBY", "PUB"};
        	changeTheme(themeInt, themes[themeInt]);
        }
        else
        {
        	logCommands.exportToLog("NO THEME SELECTED");
        }

        return result[0];
    }
    
    //added in 2.2.4 - checks the running directory for any MCC configuration files, then applies the settings
    public static String checkForConfigFile()
    {
    	String currentDir = getCurrentDir();
    	
    	File mccConfig = new File(currentDir, "MCC-Settings.config");
    	if(mccConfig.exists())
    	{
    		System.out.println("MCC-Settings.config file detected");
    		logCommands.exportDevLogItem("MCC-Settings.config file detected");
    		applySettingsFromConfigFile(currentDir);
    	}
    	else
    	{
    		changeTheme(2, "startedApp");
    		System.out.println("No MCC-Settings.config file detected");
    		logCommands.exportDevLogItem("No MCC-Settings.config file detected");
    	}
    	
    	return currentDir;
    }
    
    public static String getCurrentDir()
    {
    	String currentDir = System.getProperty("user.dir");
    	    	
    	System.out.println("Current dir hosting MCC.jar: " + currentDir);
    	logCommands.exportDevLogItem("Current dir hosting MCC.jar: " + currentDir);
    	
    	return currentDir;
    }
    
    //added in 2.2.8 to check if MCC is in a Zip file. It will alert the user
    public static String zipFileAlert()
    {
    	JOptionPane.showMessageDialog(labelVersion, "Unable to create the MCC-TRACE file. This likely means\nthat MCC.jar is not unzipped or was not ran as admin.\n\nPlease ensure MCC is unzipped and elevated before you\nproceed.", "CHECK MCC's LOCATION ALERT", JOptionPane.ERROR_MESSAGE);
    	
    	return "";
    }
    
    public static String applySettingsFromConfigFile(String currentDir)
    {    	
    	File mccConfig = new File(currentDir, "MCC-Settings.config");
    	if(mccConfig.exists())
    	{
    		Path mccFile = Paths.get(currentDir + "\\MCC-Settings.config");
            try 
            {
            	Boolean foundTheme = false;
                BufferedReader reader = Files.newBufferedReader(mccFile);
                String line;

                while ((line = reader.readLine()) != null) 
                {
                	
                	if(line.contains("SFTP Gen: "))
                	{
                		String genChoice = line.replace("SFTP Gen: ", "");
                		if(genChoice.equals("true"))
                		{
                			sftpGenStatus = true;
                			channelExport.setSFTPGeneration(true);
                		}
                		else if(genChoice.equals("false"))
                		{
                			sftpGenStatus = false;
                			channelExport.setSFTPGeneration(false);
                		}
                		else
                		{
                			logCommands.exportDevLogItem("Invalid SFTP Channel generation setting in 'MCC-Settings.config' file. Ignorning");
                		}
                	}
                	else if(line.contains("Backup Gen: "))
                	{
                		String genChoice = line.replace("Backup Gen: ", "");
                		if(genChoice.equals("true"))
                		{
                			mccBackupGenStatus = true;
                			channelExport.setAutoBackupChannelGeneration(true);
                		}
                		else if(genChoice.equals("false"))
                		{
                			mccBackupGenStatus = false;
                			channelExport.setAutoBackupChannelGeneration(false);
                		}
                		else
                		{
                			logCommands.exportDevLogItem("Invalid 'MCC- Backup Channel' generation setting in 'MCC-Settings.config' file. Ignorning");
                		}
                	}
                	else if(line.contains("Theme: "))
                	{                		
                		String targetTheme = line.replace("Theme: ", "");
                		String[] themes = {"ORIGINAL", "DARK", "LIGHT", "OCEAN", "BAD LANDS", "MERBY", "RAVENS", "MINT", "GAMECUBE", "LABDAQ", "EMBER", "UNICORN", "SHELBY", "PUB"};
                		for(int mythemes=0;mythemes<themes.length;mythemes++)
                		{
                			if(targetTheme.equals(themes[mythemes]))
                			{
                				readThemeFromConfigFile = true;
                				foundTheme = true;
                				changeTheme(mythemes, themes[mythemes]);
                			}
                		} 
                	}
                }
                reader.close();
                
                if(foundTheme == false)
        		{
        			readThemeFromConfigFile = true;
        			changeTheme(2, "LIGHT");
        		}
            } 
            catch (IOException e) 
            {
                e.printStackTrace();
            }
    	}
    	else
    	{
    		System.out.println("File is not accessible or is corrupt. No action taken");
    		logCommands.exportToLog("File is not accessible or is corrupt. No action taken");
    	}
    	
    	return currentDir;
    }
    
    public static String writeConfigFile()
    {
    	Path mccFile = Paths.get(getCurrentDir()+"\\MCC-Settings.config");
    	    	
    	//String textToWrite = "# *************************************************************************\n# ***              DO NOT TOUCH OR EDIT THIS FILE!                      ***\n# *************************************************************************\nTheme: " + themeName.toUpperCase();
    	String textToWrite = "# *************************************************************************\n# ***              DO NOT TOUCH OR EDIT THIS FILE!                      ***\n# *************************************************************************\nSFTP Gen: " + sftpGenStatus + "\nBackup Gen: " + mccBackupGenStatus + "\nTheme: " + loadTheme.toUpperCase();
    	
    	try 
    	{
            //If the file exists, it will overwrite the content
            Files.write(mccFile, textToWrite.getBytes(), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            System.out.println("Config file written successfully!");
            logCommands.exportDevLogItem("Config file written successfully!");
        } 
    	catch (IOException e) 
    	{
            e.printStackTrace();
        }
    	
    	return "file written";
    }
    
    public static boolean returnDevLogChoice()
    {
    	return devLogSet;
    }
    
    public static String pushAlertThrough()
    {
    	logCommands.exportToLog("NOTE: Please be patient as this may take up to 2 minutes to run");
    	return "pushed";
    }  
    
    public static String displayDupeSQLWindowMessage()
    {
    	JOptionPane.showMessageDialog(labelVersion, "ERROR: Unable to open SQL Search Window.\n\nOnly 1 SQL Search window can be open at a time.\nPlease close the open window and try again.", "SQL SEARCH WARNING" , JOptionPane.ERROR_MESSAGE);
    	return "Window opened";
    }
    
    public static boolean setIfBackupWasRun()
    {
    	backupRunForBlowout = true;
    	return backupRunForBlowout;
    }
    
    public static String displayCorruptDBPopup()
    {
    	//Will display 3 times before not displaying any more for the current session
    	if(popupNo < 3)
    	{
    		popupNo++;
    		JOptionPane.showMessageDialog(labelVersion, "MCC was unable to successfully access the Mirth database.\n\nAn error related to Log file corruption was thrown.\nIt is suggested to run a 'REPAIR CORRUPT DB' under\nthe 'MORE FUNCTIONS' button.", "LOG FILE CORRUPTION WARNING" , JOptionPane.WARNING_MESSAGE);
    	}
    	
    	return "Window opened";
    }
    
    //Added in 2.2.10 to show a loading icon when running several different commands
    public static void runTaskWithLoading(Component parentComponent, Runnable task) 
    {
        //Snaps loading bar to the main MCC application
        java.awt.Window parentWindow = javax.swing.SwingUtilities.getWindowAncestor(parentComponent);
        if (parentWindow == null && parentComponent instanceof java.awt.Window) 
        {
            parentWindow = (java.awt.Window) parentComponent;
        }

        final JDialog loadingDialog;
        if (parentWindow instanceof java.awt.Frame) 
        {
            loadingDialog = new JDialog((java.awt.Frame) parentWindow, "Processing...", true);
        } 
        else if (parentWindow instanceof java.awt.Dialog) 
        {
            loadingDialog = new JDialog((java.awt.Dialog) parentWindow, "Processing...", true);
        } 
        else 
        {
            loadingDialog = new JDialog(frame, "Processing...", true);
        }

        loadingDialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        
        //Progress bar setup
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(javax.swing.BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(progressBar, BorderLayout.CENTER);

        loadingDialog.add(panel);
        loadingDialog.pack();
        loadingDialog.setLocationRelativeTo(parentWindow);

        //Execute long-running task in SwingWorker
        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() 
        {
            @Override
            protected Void doInBackground() throws Exception 
            {
                task.run();
                return null;
            }

            @Override
            protected void done() {
                loadingDialog.dispose();
            }
        };

        worker.execute();
        loadingDialog.setVisible(true); //Blocks user interaction while task runs
    }
    
    //New called logic to export channels
    private static void executeExport(String host) 
    {
        logCommands.exportToLog("Performing backup. NOTE: Please be patient as this may take up to 2 minutes to run");
        Main.setBackupFolder();
        channelExport.isFullMirthExportCheck("NO");
        System.out.println("PERFORMING CHANNEL BACKUP");
        logCommands.exportDevLogItem("PERFORMING CHANNEL BACKUP");
        
        channelExport exportChannels = new channelExport();
        channelExport.exportChannels(host);
        
        channelExport exportMetadata = new channelExport();
        try 
        {
            channelExport.exportMetadata(host);
        } 
        catch (FileNotFoundException e1) 
        {
            e1.printStackTrace();
        }
        
        logCommands.returnArchivedChannels(Main.getBackupFolder() + "\\channelBackup\\");
        Main.deleteBuildingBlockFiles();
    }
    
    //Updated 2.2.10 logic for full exports to utilize the loading bar
    private static void executeFullExport(String host)
    {
    	channelExport.clearChannelFolder();
        Main.setBackupFolder();
        logCommands.exportToLog("PERFORMING FULL MIRTH CONFIGURATION EXPORT");
        logCommands.exportToLog("NOTE: Please be patient as this may take up to 2 minutes to run");
        //pushAlertThrough();
        channelExport.isFullMirthExportCheck("YES");
        
        //String host = Main.returnHost();
        channelExport exportChannels = new channelExport();
        channelExport.exportChannels(host);
        channelExport exportMetadata = new channelExport();
        try 
        {
            channelExport.exportMetadata(host);
        } 
        catch (Exception e1) 
        {
        	System.out.println("UNABLE TO EXPORT CHANNEL METADATA");
        	logCommands.exportDevLogItem("UNABLE TO EXPORT CHANNEL METADATA");
            e1.printStackTrace();
        }
        channelExport.isFullMirthExportCheck("NO");
        logCommands.exportToLog("EXPORTED - Channels and Metadata");

        try 
        {
            fullConfigExport.exportChannelGroups(host);
        } 
        catch (SQLException e1) 
        {
            e1.printStackTrace();
        }
        //setLogWindow();
        catch (FileNotFoundException e1)
        {
            e1.printStackTrace();
        }
        Main.deleteBuildingBlockFiles(); //RE-ENABLE ME: 
        logCommands.exportToLog("Full configuration exported to: " + Main.getBackupFolder() +"fullMirthExport");
    }

    
    
	public static void displayOldMirthWarning(int warningCount, String mirthVersion) 
	{
	    if(warningCount >= 3)
	    {
	    	JOptionPane.showMessageDialog(labelVersion, "WARNING! PLEASE READ BEFORE PROCEEDING:\nMirth Version " + mirthVersion + " detected!\n\nMCC only exports data on versions 3.0.1 and higher (3.0.0 MIGHT export, but hasn't been tested).\nThis is due to versions <3.0.0 having different table structures that are not compatible with MCC.\n\nPlease either:\n\n1. Use a legacy tool (such as Merby)\n2. Export the client's database and use a 3rd party tool (like DBeaver) to gather data.\n\nNOTE: Functionality such as CHECK UN, RESET UN & PW, REPAIR CORRUPT DB\nare still able to run as they're not version specific functions.", "OLD MIRTH VERSION DETECTED" , JOptionPane.WARNING_MESSAGE);
	    	logCommands.exportToLog("WARNING!: Unable to export data due to the Mirth version being too old.");
	    }    	
	}
}