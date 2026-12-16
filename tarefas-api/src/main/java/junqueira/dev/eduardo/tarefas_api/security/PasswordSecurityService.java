/*
 * Purpose is Hashes new passwords with BCypt (strength 12), AND still understands my old 
 * PBKDF2 hashes (admin/eduardo) from gestao_tarefas.sql
 * 
 */
package junqueira.dev.eduardo.tarefas_api.security;

import junqueira.dev.eduardo.tarefas_api.config.SecurityProperties;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.MessageDigest;
import java.util.Base64;

@Service//marks this as a Spring service Bean (business logic layer)
//so other classes can inject it
public class PasswordSecurityService {

	private final BCryptPasswordEncoder bcrypt;
	
	public PasswordSecurityService(SecurityProperties properties) {// Constructor
		//String automatically injects SecurityProperties, reads strength =12
		//builds new BCryptPasswordEncoder(12)
		int strength = properties.getPassword().getEncoder().getStrength();
		this.bcrypt = new BCryptPasswordEncoder(strength);
	}
	
	public String hash(String rawPassword) {//turns a plain password (e.g. "myPass")
		//into a salted BCrypt hash ($2a$12$...) when a user registers.
		return bcrypt.encode(rawPassword);
	}
	
	public boolean verify(String rawPassword, String storedHash) {
		//rejects null safely
		if (rawPassword == null || storedHash == null) {
			return false;
		}
		//if storedHash starts with "$2" (all BCrypt hashes start with $2a$, $2b$, $2c$)
		//uses bcrypt.matches(...)
		if(storedHash.startsWith("$2")) {
			return bcrypt.matches(rawPassword, storedHash);
		}
		/*
		 * Otherwise falls back to verifyLegacyPbkdf2(...) so
		 * your existing admin/eduardo users in MySQL can still log in.!
		 * 
		 */
		return verifyLegacyPbkdf2(rawPassword, storedHash);
	}
	//returns true for old PBKDF2 hashes so during login we can automatically re-hash them into BCrypt 12 in MySQL!
	
	public boolean needsUpgradeToBcrypt(String storedHash) {
		return storedHash != null && !storedHash.startsWith("$2");
		
	}
	/*
	 * splits 120000:salt:hash, recalculates PBKDF2WithHmacSHA256,
	 * and compares with MessageDigest.isEqual(...)
	 *(constant-time comparison that prevents timing attacks) 
	 */
	private boolean verifyLegacyPbkdf2(String password, String stored) {
		try {
			String[] parts= stored.split(":");
			if (parts.length != 3) return false;
			int iterations = Integer.parseInt(parts[0]);
			byte[] salt = Base64.getDecoder().decode(parts[1]);
			byte[]expected = Base64.getDecoder().decode(parts[2]);
			
			PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations,256);
			byte[] calculated = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
					.generateSecret(spec).getEncoded();
			return MessageDigest.isEqual(expected, calculated);
		} catch(Exception e) {
			return false;
			
		}
	}
	
}
