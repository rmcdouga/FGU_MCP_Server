package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters;

import static java.util.Objects.*;

import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgServerState;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgBridge;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@RestController
@RequestMapping("/bridge")
public class FgBridgeInController  {
	private static final Logger log = LoggerFactory.getLogger(FgBridgeInController.class);
	
	private static final String MISSING_PARAM_ERROR_MESSAGE = "%s parameter was not provided in %s request";
	private static final String INVALID_INFO_ERROR_MESSAGE = "info parameter must be a valid JSON object";
	
	private final FgBridgeIn fgBridgeIn;
	private final JsonMapper jsonMapper;

	public FgBridgeInController(FgBridgeIn fgBridgeIn, JsonMapper jsonMapper) {
		this.fgBridgeIn = fgBridgeIn;
		this.jsonMapper = jsonMapper;
		super();
	}
	
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-1&info=%7B%22ruleset%22%3A%225E%22%2C%22host%22%3Atrue%2C%22version%22%3A%220.4.12%22%2C%22campaign%22%3A%22SimpleTestCampaign%22%7D
	@GetMapping("hello")
	public String hello(String token, String session, String _fgmcp_req, String info, String recover) {
		final String methodName = "hello";
		return fgBridgeIn.hello(requireNonNullElseThrow(token, ()->new FgServerState.InvalidTokenException(MISSING_PARAM_ERROR_MESSAGE.formatted("token", methodName))), 
								requireNonNullElseThrow(session, ()->new FgServerState.InvalidSessionException(MISSING_PARAM_ERROR_MESSAGE.formatted("session", methodName))), 
								_fgmcp_req, 
								validateInfoObject(requireNonNullElse(info, "{}")), 
								recover);
	}

	private String validateInfoObject(String info) {
		try {
			JsonNode infoNode = jsonMapper.readTree(info);
			if (infoNode == null || !infoNode.isObject()) {
				throw new FgBridge.InvalidInfoException(INVALID_INFO_ERROR_MESSAGE);
			}
		} catch (JacksonException ex) {
			throw new FgBridge.InvalidInfoException(INVALID_INFO_ERROR_MESSAGE, ex);
		}
		return info;
	}
	
	private static <T, E extends Throwable> T requireNonNullElseThrow(T param, Supplier<E> exceptionSupplier) throws E {
		if (param == null) {
			throw exceptionSupplier.get();
		}
		return param;
	}
	
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-15&ai_after=0
	@GetMapping("guard")
	public String guard(String token, String session, String _fgmcp_req, String ai_after) {
		final String methodName = "guard";
		return fgBridgeIn.guard(requireNonNullElseThrow(token, ()->new FgServerState.InvalidTokenException(MISSING_PARAM_ERROR_MESSAGE.formatted("token", methodName))), 
								requireNonNullElseThrow(session, ()->new FgServerState.InvalidSessionException(MISSING_PARAM_ERROR_MESSAGE.formatted("session", methodName))), 
								requireNonNull(_fgmcp_req, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("_fgmcp_req", methodName)), 
								requireNonNull(ai_after, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("ai_after", methodName)));		
	}
	
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-9&epoch=eaf6c28a9adb516b8c234feb
	@GetMapping("poll")
	public String poll(String token, String session, String _fgmcp_req, String epoch) {
		final String methodName = "poll";
		return fgBridgeIn.poll(requireNonNullElseThrow(token, ()->new FgServerState.InvalidTokenException(MISSING_PARAM_ERROR_MESSAGE.formatted("token", methodName))), 
							   requireNonNullElseThrow(session, ()->new FgServerState.InvalidSessionException(MISSING_PARAM_ERROR_MESSAGE.formatted("session", methodName))), 
							   requireNonNull(_fgmcp_req, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("_fgmcp_req", methodName)),
							   requireNonNull(epoch, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("epoch", methodName)));
	}
	
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-22&ai_after=0
	@GetMapping("tick")
	public String tick(String token, String session, String _fgmcp_req, String ai_after) {
		final String methodName = "tick";
		return fgBridgeIn.tick(requireNonNullElseThrow(token, ()->new FgServerState.InvalidTokenException(MISSING_PARAM_ERROR_MESSAGE.formatted("token", methodName))), 
							   requireNonNullElseThrow(session, ()->new FgServerState.InvalidSessionException(MISSING_PARAM_ERROR_MESSAGE.formatted("session", methodName))),
							   requireNonNull(_fgmcp_req, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("_fgmcp_req", methodName)),
							   requireNonNull(ai_after, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("ai_after", methodName)));		
	}
	
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-22&total=1&transfer=1&upload=1&data=%7B%22type%22%3A%22text%22%2C%22content%22%3A%22Hello+World.%22%7D&index=1
	@GetMapping("upload")
	public String upload(String token, String session, String _fgmcp_req, String total, String transfer, String upload, String data, String index) {
		final String methodName = "upload";
		return fgBridgeIn.upload(requireNonNullElseThrow(token, ()->new FgServerState.InvalidTokenException(MISSING_PARAM_ERROR_MESSAGE.formatted("token", methodName))), 
								 requireNonNullElseThrow(session, ()->new FgServerState.InvalidSessionException(MISSING_PARAM_ERROR_MESSAGE.formatted("session", methodName))),
								 requireNonNull(_fgmcp_req, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("_fgmcp_req", methodName)),
								 requireNonNull(total, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("total", methodName)),
								 requireNonNull(transfer, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("transfer", methodName)),
								 requireNonNull(upload, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("upload", methodName)),
								 requireNonNull(data, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("data", methodName)),
								 requireNonNull(index, ()->MISSING_PARAM_ERROR_MESSAGE.formatted("index", methodName)));	
	}
	
	 @ExceptionHandler(NullPointerException.class)
	 @ResponseStatus(HttpStatus.BAD_REQUEST) // Returns 400
	    public String handleNullPointer(NullPointerException ex) {
		 	log.error("NullPointerException occurred: {}", ex.getMessage(), ex);
	        return "{\"ok\": false, \"error\": \"%s\"}".formatted(ex.getMessage());
	    }

	 @ExceptionHandler(FgBridge.InvalidInfoException.class)
	 @ResponseStatus(HttpStatus.BAD_REQUEST)
	    public String handleInvalidInfo(FgBridge.InvalidInfoException ex) {
		 	log.error("InvalidInfoException occurred: {}", ex.getMessage(), ex);
	        return "{\"ok\": false, \"error\": \"%s\"}".formatted(ex.getMessage());
	    }

	 @ExceptionHandler(FgServerState.InvalidTokenException.class)
	 @ResponseStatus(HttpStatus.UNAUTHORIZED) // Returns 401
	    public String handleFgServerStateExceptiont(FgServerState.InvalidTokenException ex) {
		 	log.error("InvalidTokenException occurred: {}", ex.getMessage(), ex);
	        return "{\"ok\": false, \"error\": \"%s\"}".formatted(ex.getMessage());
	    }

	 @ExceptionHandler(FgServerState.InvalidSessionException.class)
	 @ResponseStatus(HttpStatus.BAD_REQUEST) // Returns 401
	    public String handleFgServerStateInvalidSessionException(FgServerState.InvalidSessionException ex) {
		 	log.error("InvalidSessionException occurred: {}", ex.getMessage(), ex);
	        return "{\"ok\": false, \"error\": \"%s\"}".formatted(ex.getMessage());
	    }
}
