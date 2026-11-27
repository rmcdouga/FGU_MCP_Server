package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import java.util.List;
import java.util.Map;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;

// This is placeholder for the state of the listener.  
// It will be used to restart processing if the listener shuts down and is restarted.
// This functionality has not yet been implemented.
public class ListenerState {
	public class Job {
		enum JobState {
			Queued,
			Running,
			Applying,
			Posting,
			Done,
			Failed,
			;
		}

        public record JobRequest(
            QueryId queryId,
            String question,
            String sender,
            String requesterRole,
            String replyVisibility,
            String character,
            String campaign,
            String ruleset
	    ) {
	    }
	    	JobState state;
	        JobRequest request;

	}

    private List<String> identity;
    private String campaign;
    private CursorLocation cursor = CursorLocation.ZERO;
    private List<Job> jobs;

//    public List<String> getIdentity() {
//		return identity;
//	}
//	public void setIdentity(List<String> identity) {
//		this.identity = identity;
//	}
//	public String getCampaign() {
//		return campaign;
//	}
//	public void setCampaign(String campaign) {
//		this.campaign = campaign;
//	}
	public CursorLocation cursor() {
		return cursor;
	}
	public ListenerState cursor(CursorLocation cursor) {
		this.cursor = cursor;
		return this;
	}
//	public List<Job> getJobs() {
//		return jobs;
//	}
//	public void setJobs(List<Job> jobs) {
//		this.jobs = jobs;
//	}
	
    
}
