package rage;

import java.awt.Color;
import java.awt.Graphics2D;

public class HealthBar {

	public static void display(int count, Graphics2D g2) {
		g2.setColor(Color.RED);

        for (int i = 0; i < count; i++) {
            g2.fillOval(i * 60, 0, 40, 40);
        }
    }
}

