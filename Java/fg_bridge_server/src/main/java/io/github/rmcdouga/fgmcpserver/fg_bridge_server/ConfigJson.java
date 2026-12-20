package io.github.rmcdouga.fgmcpserver.fg_bridge_server;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.stream.Collectors;

import tools.jackson.databind.json.JsonMapper;

/*
 * 
 */
public record ConfigJson(
		String token,
		int port,
		Map<String, Path> sourceRoots,
		Path fg_data
		) {
	
	
	public static class ConfigJsonFactory {
		private final JsonMapper jsonMapper;


		public ConfigJsonFactory(JsonMapper jsonMapper) {
			this.jsonMapper = jsonMapper;
			super();
		}

		public ConfigJson fromPath(Path configJsonPath) throws IOException {
			if (Files.isDirectory(configJsonPath)) {
				configJsonPath = configJsonPath.resolve("config.json");
			}
			return fromString(Files.readString(configJsonPath));
		}

		public ConfigJson fromString(String jsonString)  {
			var jsonData = jsonMapper.readTree(jsonString);
			var token = jsonData.at("/token").asString();
			var port = jsonData.at("/port").asInt();
			var sourceRoots = jsonData.at("/source_roots")
									  .propertyStream()
									  .collect(Collectors.toMap(
											  e->e.getKey(),
											  e->Path.of(e.getValue().asString())
											  ));
			var fg_data = Path.of(jsonData.at("/fg_data").asString());
			return new ConfigJson(token, port, sourceRoots, fg_data);
			}
//			
//			var jsonData = jsonFactory.fromJsonString(jsonString);
//			var token = jsonData.getStringAt("/token").orElseThrow();
//			var port = jsonData.getIntAt("/port").orElseThrow();
//			var sourceRoots = jsonData.toMapOfString("/source_roots")
//									  .entrySet().stream()
//									  .collect(Collectors.toMap(
//											  e->e.getKey(),
//											  e->Path.of(e.getValue())
//											  ));
//			var fg_data = Path.of(jsonData.getStringAt("/fg_data").orElseThrow());
//			return new ConfigJson(token, port, sourceRoots, fg_data);
//		}
	}
}


