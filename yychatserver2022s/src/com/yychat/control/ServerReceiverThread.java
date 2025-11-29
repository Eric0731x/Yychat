package com.yychat.control;

import com.yychat.model.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.*;
public class ServerReceiverThread extends Thread{
	Socket s;
	public ServerReceiverThread(Socket s){
		this.s = s;
	}
	@Override
	public void run(){
		while(true){
			try{
				System.out.println("服务线程正在运行中...");
				ObjectInputStream ois = new ObjectInputStream(s.getInputStream());
				Message mess = (Message)ois.readObject();
				if(mess.getMessageType().equals(MessageType.USER_EXIT_SERVER_THREAD_CLOSE)){
					String sender=mess.getSender();
					mess.setMessageType(MessageType.USER_EXIT_CLIENT_THREAD_CLOSE);
					sendMessage(s,mess);
					System.out.println(sender+"用户退出了！正在关闭其服务线程");
					s.close();
					break;
				}
				if(mess.getMessageType().equals(MessageType.ADD_NEW_FRIEND)){
					String sender=mess.getSender();
					String newFriend=mess.getContent();
					if(DBUtil.seekUser(newFriend)){
						if(DBUtil.seekFriend(sender,newFriend,1)){
							mess.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND);
						}else{
							DBUtil.insertIntoFriend(sender,newFriend,1);
							String allFriend=DBUtil.seekAllFriend(sender, 1);
							mess.setContent(allFriend);
							mess.setMessageType(MessageType.ADD_NEW_FRIEND_SUCCESS);
						}
					}else{
						mess.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER);
					}
					Socket ss=(Socket)YychatServer.hmSocket.get(sender);
					sendMessage(ss,mess);
				}
				// 好友添加申请：转发给目标用户，在线则弹窗审批
				if(mess.getMessageType().equals(MessageType.ADD_FRIEND_REQUEST)){
					String sender=mess.getSender();
					String target=mess.getContent();
					if(DBUtil.seekUser(target)){
						Socket ts=(Socket)YychatServer.hmSocket.get(target);
						if(ts!=null){
							ObjectOutputStream oos = new ObjectOutputStream(ts.getOutputStream());
							oos.writeObject(mess);
						}else{
							Message back=new Message();
							back.setSender("Server");
							back.setReceiver(sender);
							back.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER);
							sendMessage((Socket)YychatServer.hmSocket.get(sender), back);
						}
					}else{
						mess.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_NO_USER);
						sendMessage((Socket)YychatServer.hmSocket.get(sender), mess);
					}
				}
				// 审批通过：建立关系并通知双方刷新
				if(mess.getMessageType().equals(MessageType.ADD_FRIEND_APPROVE)){
					String requester=mess.getContent();
					DBUtil.insertIntoFriend(requester, mess.getSender(), 1);
					String allReq = DBUtil.seekAllFriend(requester,1);
					Message backReq=new Message(); backReq.setSender("Server"); backReq.setReceiver(requester); backReq.setMessageType(MessageType.ADD_NEW_FRIEND_SUCCESS); backReq.setContent(allReq);
					sendMessage((Socket)YychatServer.hmSocket.get(requester), backReq);
					String allAppr = DBUtil.seekAllFriend(mess.getSender(),1);
					Message backAppr=new Message(); backAppr.setSender("Server"); backAppr.setReceiver(mess.getSender()); backAppr.setMessageType(MessageType.ADD_NEW_FRIEND_SUCCESS); backAppr.setContent(allAppr);
					sendMessage((Socket)YychatServer.hmSocket.get(mess.getSender()), backAppr);
				}
				// 审批拒绝：通知请求方
				if(mess.getMessageType().equals(MessageType.ADD_FRIEND_REJECT)){
					String approver=mess.getSender();
					String requester=mess.getContent();
					Message back=new Message(); back.setSender("Server"); back.setReceiver(requester); back.setMessageType(MessageType.ADD_NEW_FRIEND_FAILURE_ALREADY_FRIEND); back.setContent("REJECT");
					sendMessage((Socket)YychatServer.hmSocket.get(requester), back);
				}
				// 删除好友
				if(mess.getMessageType().equals(MessageType.DELETE_FRIEND)){
					String master = mess.getSender();
					String slave = mess.getContent();
					int affected = DBUtil.deleteFriend(master, slave, 1);
					if (affected > 0) {
						mess.setMessageType(MessageType.DELETE_FRIEND_SUCCESS);
						String allFriend = DBUtil.seekAllFriend(master, 1);
						mess.setContent(allFriend);
					} else {
						mess.setMessageType(MessageType.DELETE_FRIEND_FAILURE);
					}
					Socket ss=(Socket)YychatServer.hmSocket.get(master);
					sendMessage(ss,mess);
				}
				if(mess.getMessageType().equals(MessageType.COMMON_CHAT_MESSAGE)){
					System.out.println(mess.getSender()+"对  "+mess.getReceiver()+"说："+mess.getContent());
					mess.setSendTime(new java.util.Date());
					DBUtil.saveMessage(mess);
					String receiver = mess.getReceiver();
					Socket rs=(Socket)YychatServer.hmSocket.get(receiver);
					System.out.print("接收方"+receiver+"的Socket"+rs);
					if(rs!=null){
						ObjectOutputStream oos = new ObjectOutputStream(rs.getOutputStream());
						oos.writeObject(mess);
					}else{
						System.out.println(receiver+"不在线上");
					}
				}
				// 已读回执：转发给消息发送方
				if(mess.getMessageType().equals(MessageType.MESSAGE_READ_RECEIPT)){
					String receiver = mess.getReceiver();
					Socket rs=(Socket)YychatServer.hmSocket.get(receiver);
					if(rs!=null){
						ObjectOutputStream oos = new ObjectOutputStream(rs.getOutputStream());
						oos.writeObject(mess);
					}
				}
				// 撤回消息：仅转发双方，不改库
				if(mess.getMessageType().equals(MessageType.MESSAGE_RECALL)){
					String receiver = mess.getReceiver();
					Socket rs=(Socket)YychatServer.hmSocket.get(receiver);
					if(rs!=null){
						ObjectOutputStream oos = new ObjectOutputStream(rs.getOutputStream());
						oos.writeObject(mess);
					}
				}
				// 上传头像：content 为 Base64，保存到 avatars/<sender>.png
				if(mess.getMessageType().equals(MessageType.AVATAR_UPLOAD)){
					try{
						java.io.File dir = new java.io.File("avatars");
						if(!dir.exists()) dir.mkdirs();
						byte[] data = java.util.Base64.getDecoder().decode(mess.getContent());
						java.nio.file.Files.write(new java.io.File(dir, mess.getSender()+".png").toPath(), data);
						} catch(IOException | IllegalArgumentException ex){ System.err.println(ex.getMessage()); }
				}
				// 拉取头像：读取 avatars/<receiver>.png 并返回 Base64
				if(mess.getMessageType().equals(MessageType.AVATAR_REQUEST)){
					try{
						java.io.File f = new java.io.File("avatars", mess.getContent()+".png");
						Message back = new Message();
						back.setSender("Server");
						back.setReceiver(mess.getSender());
						back.setMessageType(MessageType.AVATAR_RESPONSE);
						if(f.exists()){
							byte[] data = java.nio.file.Files.readAllBytes(f.toPath());
							back.setContent(java.util.Base64.getEncoder().encodeToString(data));
						}else{
							back.setContent("");
						}
						sendMessage(s, back);
						} catch(IOException | IllegalArgumentException ex){ System.err.println(ex.getMessage()); }
				}
                if(mess.getMessageType().equals(MessageType.REQUEST_ONLINE_FRIEND)){
                    java.util.Set<String> onlineFriendSet = YychatServer.hmSocket.keySet();
                    java.util.Iterator<String> it = onlineFriendSet.iterator();
					String onlineFriend = "";
					while(it.hasNext()){
						onlineFriend = " "+(String)it.next()+onlineFriend;
					}
					mess.setReceiver(mess.getSender());
					mess.setSender("Server");
					mess.setMessageType(MessageType.RESPONSE_ONLINE_FRIEND);
					mess.setContent(onlineFriend);
					sendMessage(s,mess);
				}
                if(mess.getMessageType().equals(MessageType.NEW_ONLINE_TO_ALL_FRIEND)){
                    mess.setMessageType(MessageType.NEW_ONLINE_FRIEND);
                    java.util.Set<String> onlineFriendSet = YychatServer.hmSocket.keySet();
                    java.util.Iterator<String> it = onlineFriendSet.iterator();
                    while(it.hasNext()){
                        String receiver=it.next();
                        mess.setReceiver(receiver);
                        Socket rs = (Socket)YychatServer.hmSocket.get(receiver);
                        sendMessage(rs,mess);
                    }
                }
				
			}catch(ClassNotFoundException | IOException e){
				System.err.println(e.getMessage());
			}
		}
			
	}
	public void sendMessage(Socket s,Message mess){
		ObjectOutputStream oos;
		try{
			oos = new ObjectOutputStream(s.getOutputStream());
			oos.writeObject(mess);
		}catch(IOException e){
			System.err.println(e.getMessage());
		}
	}
}
