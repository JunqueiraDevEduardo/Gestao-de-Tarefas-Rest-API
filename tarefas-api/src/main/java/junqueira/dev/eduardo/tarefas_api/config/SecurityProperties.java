/*
 * Purpose is reads my 3 custom lines from application.properties(app.security.*) into a clean Java object. 
 */
package junqueira.dev.eduardo.tarefas_api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component  //Tells Spring to create and manage one instance (Bean) of this class automatically
@ConfigurationProperties(prefix="app.security")//automatically binds every property starting with app.security. in aplicatio.properties

//app.security.jwt.secret --> jwt.secret
//app.security.jwt.expiration-ms-->jwt.expirationMs (Spring converts kebab-case 
//expiration-ms to camelCase expirationMs automatically!)
//app.security.password.encoder.strength-->password.encoder.strength (Default = 12.)

//static class Jwt, Password, Encoder - nested classes that mirror the dot structure
//(app.security --> .jwt/.password.encoder)

//Getters & setters -required by Spring Boot to inject the values from application.properties when the app starts.
public class SecurityProperties {

	private Jwt jwt = new Jwt();
	private Password password = new Password();
	
	public Jwt getJwt() {return jwt;}
	public void setJwt(Jwt jwt) {this.jwt = jwt;}
	
	public Password getPassword() {return password;}
	public void setPassword(Password password) {this.password=password;}
	
	public static class Jwt{
		private String secret;
		private long expirationMs =3600000;//1h 
		
		// Public getter allows JwtService to read the configured signing secret.
		public String getSecret() {return secret;}
		public void setSecret(String secret) {this.secret=secret;}
		
		public long getExpirationMs() {return expirationMs;}
		public void setExpirationMs(long expirationMs) {this.expirationMs=expirationMs;}
	}
	
	public static class Password{
		private Encoder encoder = new Encoder();
		
		public Encoder getEncoder() {return encoder;}
		public void setEncoder(Encoder encoder) {this.encoder=encoder;}
		
		public static class Encoder{
			private int strength = 12;
			
			public int getStrength() {return strength;}
			// The corrected setter lets Spring bind app.security.password.encoder.strength.
			public void setStrength(int strength) {this.strength = strength;}
		}
	}
	
}
