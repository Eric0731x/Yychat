package com.yychat.view;
import com.yychat.control.YychatClientConnection;
import com.yychat.model.*;
import java.awt.Color;
import java.awt.event.*;
import java.io.*;
import javax.swing.*;

public class FriendChat extends JFrame implements ActionListener{
	JTextArea jta;
	JScrollPane jsp;
	JTextField jtf;
	JButton jb;
	JButton jbEmoji;
	JButton jbRecall;
	
	String sender;
	String receiver;
	
	public FriendChat(String sender,String receiver) {
		
		//传参（自己添加）
		this.sender = sender;
	    this.receiver = receiver;
		
		jta=new JTextArea();
		jta.setForeground(Color.red);
		jsp=new JScrollPane(jta);
		this.add(jsp,"Center");
		
		jtf=new JTextField(15);
		jb=new JButton("发送");
		jbRecall=new JButton("撤回最后一条");
		jbEmoji=new JButton("表情");
		jb.addActionListener(this);
		jbRecall.addActionListener(this);
		jbEmoji.addActionListener(this);
		jb.setForeground(Color.blue);
		JPanel jp=new JPanel();
		jp.add(jtf);jp.add(jb);jp.add(jbRecall);jp.add(jbEmoji);
		this.add(jp,"South");
		
		this.setSize(350,250);
		/*
		this.setDefaultCloseOperation(EXIT_ON_CLOSE);
		*/
		this.setLocationRelativeTo(null);
		this.setTitle(sender+"to"+receiver+"的聊天界面");
		this.setIconImage(new ImageIcon("images/duck2.gif").getImage());
		// 不在构造函数中显示窗口或发送网络请求，避免 "this" 泄漏
	}
	public static void main(String[] args) {
	//FriendChat fc=new FriendChat();

	}

	public void open(){
		this.setVisible(true);
		Message receipt = new Message();
		receipt.setSender(sender);
		receipt.setReceiver(receiver);
		receipt.setMessageType(MessageType.MESSAGE_READ_RECEIPT);
		try{
			ObjectOutputStream oos = new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
			oos.writeObject(receipt);
		}catch(IOException ex){
			System.err.println(ex.getMessage());
		}
	}
	
	public void append(Message mess){
		jta.append(mess.getSendTime().toString()+"\r\n"+mess.getSender()+"对你说:"+mess.getContent()+"\r\n");
	}

	
	
	@Override
	public void actionPerformed(ActionEvent e) {
	if(e.getSource()==jb) {
		jta.append(jtf.getText()+"\r\n");
		//创建和发送Message类对象
		Message mess=new Message();
		mess.setSender(sender);
		mess.setReceiver(receiver);
		mess.setContent(jtf.getText());
		mess.setMessageType(MessageType.COMMON_CHAT_MESSAGE);
		try {
			OutputStream os=YychatClientConnection.s.getOutputStream();
			ObjectOutputStream oos =new ObjectOutputStream(os);
			oos.writeObject(mess);

		}catch (IOException el) {
			System.err.println(el.getMessage());
		}
		// Kimi 本地占位回复
		if("@Kimi".equals(receiver)){
			String reply = com.yychat.control.KimiClient.chat(jtf.getText());
			Message bot = new Message();
			bot.setSendTime(new java.util.Date());
			bot.setSender("Kimi");
			bot.setReceiver(sender);
			bot.setContent(reply);
			append(bot);
		}
		}
		if(e.getSource()==jbRecall){
			Message recall=new Message();
			recall.setSender(sender);
			recall.setReceiver(receiver);
			recall.setContent("LAST");
			recall.setMessageType(MessageType.MESSAGE_RECALL);
			try{
				ObjectOutputStream oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
				oos.writeObject(recall);
			}catch(IOException ex){
				System.err.println(ex.getMessage());
			}
		}
		if(e.getSource()==jbEmoji){
			JFileChooser chooser = new JFileChooser(new java.io.File("images"));
			int ret = chooser.showOpenDialog(this);
			if(ret == JFileChooser.APPROVE_OPTION){
				java.io.File file = chooser.getSelectedFile();
				Message emo=new Message();
				emo.setSender(sender);
				emo.setReceiver(receiver);
				emo.setContent("EMOJI:"+file.getName());
				emo.setMessageType(MessageType.COMMON_CHAT_MESSAGE);
				try{
					ObjectOutputStream oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
					oos.writeObject(emo);
				}catch(IOException ex){
					System.err.println(ex.getMessage());
				}
			}
		}
	}

}
