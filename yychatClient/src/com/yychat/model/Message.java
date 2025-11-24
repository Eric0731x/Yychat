package com.yychat.model;
import java.io.Serializable;
import java.util.Date;

public class Message implements Serializable,MessageType{
	String messageType;
	String sender;
	String content;
	String receiver;
	Date sendTime;
	
	public Date getSendTime() {
		return sendTime;
	}
	public void setSendTime(Date sendTime) {
		this.sendTime=sendTime;
	}
	public String getMessageType() {
		return messageType;
	}
	
	public void setMessageType(String messageType) {
		this.messageType=messageType;
	}
	public String getSender() {
		return sender;
	}
	public void setSender(String sender) {
		this.sender=sender;
	}
	
    public String getReceiver() { 
    	return receiver; 
    }
    public void setReceiver(String receiver) { 
    	this.receiver = receiver; 
    }

    public String getContent() { 
    	return content; 
    }
    
    public void setContent(String content) { 
    	this.content = content;
    }

}
