package com.yychat.control;
import com.yychat.model.*;
import com.yychat.view.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.*;
import javax.swing.*;
public class ClientReceiverThread extends Thread{
	Socket s;
	public ClientReceiverThread(Socket s){
		this.s = s;
	}
	@Override
	public void run(){
		while(true){
			try{
				ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
				Message mess = (Message)ois.readObject();
				if(mess.getMessageType().equals(MessageType.USER_EXIT_CLIENT_THREAD_CLOSE)){
					System.out.println("关闭"+mess.getSender()+"用户接收线程");
					s.close();
					break;
				}
				if(mess.getMessageType().equals(MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER)){
					JOptionPane.showMessageDialog(null,"新好友名字不存在，添加好友失败!");
				}
				if(mess.getMessageType().equals(MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND)){
					JOptionPane.showMessageDialog(null, "该用户已经是好友了，不能重复添加！");
				}
				if(mess.getMessageType().equals(MessageType.ADD_NEW_FRIEND_SUCCESS)){
					JOptionPane.showMessageDialog(null,"添加好友成功！");
					String sender=mess.getSender();
					FriendList f1=(FriendList)ClientLogin.hmFriendList.get(sender);
					String allFriend=mess.getContent();
					f1.showAllFriend(allFriend);
				}
				// 收到好友添加申请：弹窗审批并回传结果
				if(mess.getMessageType().equals(MessageType.ADD_FRIEND_REQUEST)){
					String requester = mess.getSender();
					int ret = JOptionPane.showConfirmDialog(null, requester+" 请求添加为好友", "好友申请", JOptionPane.YES_NO_OPTION);
					Message resp = new Message();
					resp.setSender(mess.getReceiver()); // 当前用户
					resp.setReceiver("Server");
					resp.setContent(requester);
					resp.setMessageType(ret==JOptionPane.YES_OPTION? MessageType.ADD_FRIEND_APPROVE: MessageType.ADD_FRIEND_REJECT);
					try{
						ObjectOutputStream oos=new ObjectOutputStream(YychatClientConnection.s.getOutputStream());
						oos.writeObject(resp);
					}catch(IOException ex){System.err.println(ex.getMessage());}
				}
				if(mess.getMessageType().equals(MessageType.DELETE_FRIEND_SUCCESS)){
					JOptionPane.showMessageDialog(null,"删除好友成功！");
					String sender=mess.getSender();
					FriendList f1=(FriendList)ClientLogin.hmFriendList.get(sender);
					String allFriend=mess.getContent();
					f1.showAllFriend(allFriend);
				}
				if(mess.getMessageType().equals(MessageType.DELETE_FRIEND_FAILURE)){
					JOptionPane.showMessageDialog(null,"删除好友失败，用户不存在或关系未建立！");
				}
				if(mess.getMessageType().equals(MessageType.COMMON_CHAT_MESSAGE)){
					System.out.println(mess.getSender()+"对  "+mess.getReceiver()+"说："+mess.getContent());
					String receiver = mess.getReceiver();
					String sender = mess.getSender();
					FriendChat fc = (FriendChat)FriendList.hmFriendChat.get(receiver+"to"+sender);
					if(fc!=null){
						// 表情预览提示
						if(mess.getContent()!=null && mess.getContent().startsWith("EMOJI:")){
							String fn = mess.getContent().substring("EMOJI:".length());
						try{
							JLabel pic = new JLabel(new ImageIcon("images/"+fn));
							JOptionPane.showMessageDialog(null, pic, mess.getSender()+" 发送了表情", JOptionPane.PLAIN_MESSAGE);
						}catch(IllegalArgumentException ex){}
						}
						fc.append(mess);
					}else{
						System.out.println("请打开"+receiver+"to"+sender+"的聊天界面");
						java.awt.Toolkit.getDefaultToolkit().beep();
					}
				}
				if(mess.getMessageType().equals(MessageType.RESPONSE_ONLINE_FRIEND)){
					FriendList fl = (FriendList)ClientLogin.hmFriendList.get(mess.getReceiver());
					fl.activeOnlineFriendIcon(mess);
				}
				if(mess.getMessageType().equals(MessageType.NEW_ONLINE_FRIEND)){
					String receiver = mess.getReceiver();
					FriendList fl = (FriendList)ClientLogin.hmFriendList.get(receiver);
					String sender = mess.getSender();
					fl.activeNewOnlineFriendIcon(sender);
				}
				// 头像响应：预览并尝试更新好友列表图标
				if(mess.getMessageType().equals(MessageType.AVATAR_RESPONSE)){
					try{
						String b64 = mess.getContent();
						if(b64!=null && !b64.isEmpty()){
							byte[] data = java.util.Base64.getDecoder().decode(b64);
							ImageIcon icon = new ImageIcon(data);
							JLabel pic = new JLabel(icon);
							JOptionPane.showMessageDialog(null, pic, "头像预览", JOptionPane.PLAIN_MESSAGE);
						}
						}catch(IllegalArgumentException ex){ System.err.println(ex.getMessage()); }
				}
				// 收到已读回执
				if(mess.getMessageType().equals(MessageType.MESSAGE_READ_RECEIPT)){
					JOptionPane.showMessageDialog(null, mess.getSender()+" 已读你的消息");
				}
				if(mess.getMessageType().equals(MessageType.MESSAGE_RECALL)){
					String receiver = mess.getReceiver();
					String sender = mess.getSender();
					FriendChat fc = (FriendChat)FriendList.hmFriendChat.get(receiver+"to"+sender);
					if(fc!=null){
						Message tip = new Message();
						tip.setSendTime(new java.util.Date());
						tip.setSender(sender);
						tip.setReceiver(receiver);
						tip.setContent("对方撤回了一条消息");
						fc.append(tip);
					}
				}
			}catch(ClassNotFoundException | IOException e){
				System.err.println(e.getMessage());
			}
		}	
	}
}
