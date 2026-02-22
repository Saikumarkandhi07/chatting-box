package com.Myown.chatting_box.dto;

public record CallEvent(
	    String type,      // CALL_REQUEST, CALL_ACCEPT, CALL_REJECT, CALL_END
	    String callId,
	    Long callerId,
	    Long receiverId,
	    String callerName
	) {}
