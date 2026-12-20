package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;

@RestController
@RequestMapping("/bridge")
public class FgBridgeInController  {
	
	private final FgBridgeIn fgBridgeIn;

	public FgBridgeInController(FgBridgeIn fgBridgeIn) {
		this.fgBridgeIn = fgBridgeIn;
		super();
	}
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-1&info=%7B%22ruleset%22%3A%225E%22%2C%22host%22%3Atrue%2C%22version%22%3A%220.4.12%22%2C%22campaign%22%3A%22SimpleTestCampaign%22%7D
	@GetMapping("hello")
	public String hello(String token, String session, String _fgmcp_req, String info) {
		return fgBridgeIn.hello(token, session, _fgmcp_req, info);		
	}
	
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-15&ai_after=0
	@GetMapping("guard")
	public String guard(String token, String session, String _fgmcp_req, String ai_after) {
		return fgBridgeIn.guard(token, session, _fgmcp_req, ai_after);		
	}
	
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-9&epoch=eaf6c28a9adb516b8c234feb
	@GetMapping("poll")
	public String poll(String token, String session, String _fgmcp_req, String epoch) {
		return fgBridgeIn.poll(token, session, _fgmcp_req, epoch);
	}
	
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-22&ai_after=0
	@GetMapping("tick")
	public String tick(String token, String session, String _fgmcp_req, String ai_after) {
		return fgBridgeIn.tick(token, session, _fgmcp_req, ai_after);		
	}
	
	// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-22&total=1&transfer=1&upload=1&data=%7B%22type%22%3A%22text%22%2C%22content%22%3A%22Hello+World.%22%7D&index=1
	@GetMapping("upload")
	public String upload(String token, String session, String _fgmcp_req, String total, String transfer, String upload, String data, String index) {
		return fgBridgeIn.upload(token, session, _fgmcp_req, total, transfer, upload, data, index);	
	}
}
