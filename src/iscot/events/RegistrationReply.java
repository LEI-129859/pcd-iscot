package iscot.events;

import java.io.Serializable;

public class RegistrationReply implements Serializable {
	private static final long serialVersionUID = 1L;

	private final boolean accepted;
	private final int deviceId;
	private final String message;

	public RegistrationReply(boolean accepted, int deviceId, String message) {
		this.accepted = accepted;
		this.deviceId = deviceId;
		this.message = message;
	}

	public boolean isAccepted() { return accepted; }
	public int getDeviceId() { return deviceId; }
	public String getMessage() { return message; }

	@Override
	public String toString() {
		return "RegistrationReply[accepted=" + accepted + ", deviceId=" + deviceId + ", message=" + message + "]";
	}
}