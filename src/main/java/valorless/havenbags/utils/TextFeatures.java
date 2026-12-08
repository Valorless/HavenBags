package valorless.havenbags.utils;

import valorless.havenbags.Lang;
import valorless.havenbags.Main;

public class TextFeatures {

	private static int[] getBarLengths(double progress, double total, int barLength) {
		double filledRatio;
		if (barLength <= 0) return new int[] {0, 0};
		if (total <= 0) {
			filledRatio = progress > 0 ? 1.0 : 0.0;
		} else {
			filledRatio = progress / total;
		}
		filledRatio = Math.max(0.0, Math.min(1.0, filledRatio));
		int filledLength = (int) (barLength * filledRatio);
		int remainingLength = barLength - filledLength;
		return new int[] {filledLength, remainingLength};
	}

	public static String createBar(double progress, double total, int barLength) {
		int[] lengths = getBarLengths(progress, total, barLength);
	    int filledLength = lengths[0];
	    int remainingLength = lengths[1];
		StringBuilder bar = new StringBuilder("[");
	    for (int i = 0; i < filledLength; i++) {
	        bar.append("⬛");
	    }
	    for (int i = 0; i < remainingLength; i++) {
	        bar.append("⬜");
	    }
	    bar.append("]");
	    return bar.toString();
	}
	
	public static String createBar(double progress, double total, int barLength, String barColor, String fillColor, char barStyle, char fillStyle) {
		int[] lengths = getBarLengths(progress, total, barLength);
	    int filledLength = lengths[0];
	    int remainingLength = lengths[1];
		StringBuilder bar = new StringBuilder(Lang.hex(barColor) + "[");
	    for (int i = 0; i < filledLength; i++) {
	    	bar.append(Lang.hex(fillColor));
	        bar.append(fillStyle);
	        //bar.append("⬛");
	    }
	    for (int i = 0; i < remainingLength; i++) {
	    	bar.append(Lang.hex(barColor));
	        bar.append(barStyle);
	        //bar.append("⬜");
	    }
	    bar.append(Lang.hex(barColor) + "]&r");
	    return bar.toString();
	}
	
	public static String createBarWeight(double progress, double total, int barLength) {
		int[] lengths = getBarLengths(progress, total, barLength);
	    int filledLength = lengths[0];
	    int remainingLength = lengths[1];
	    char fillStyle = Lang.parsePlaceholderChar(Main.weight.getString("fill-style"));
	    char barStyle = Lang.parsePlaceholderChar(Main.weight.getString("bar-style"));
	    String fillColor = Lang.parse(Main.weight.getString("fill-color"), null);
	    String barColor = Lang.parse(Main.weight.getString("bar-color"), null);
	    String barStart = Lang.parse(Main.weight.getString("bar-start"), null);
	    String barEnd = Lang.parse(Main.weight.getString("bar-end"), null);
	    
		StringBuilder bar = new StringBuilder(barColor + barStart);
	    for (int i = 0; i < filledLength; i++) {
	    	bar.append(fillColor);
	        bar.append(fillStyle);
	    }
	    for (int i = 0; i < remainingLength; i++) {
	    	bar.append(barColor);
	        bar.append(barStyle);
	    }
	    bar.append(barColor + barEnd + "§r");
	    return bar.toString();
	}
	
	public static String limitCharacters(String text, int length) {
		String t = "";
		try {
			if(length > text.length()) length = text.length();
			for(int i = 0; i < length; i++) {
				t = t + text.charAt(i);
			}
		} catch (Exception e) { return text; }
		return t;
	}
	
	public static String limitDecimal(String text, int length) {
		String t = "";
		try {
			String[] split = text.split("\\.");
			t = split[0] + ".";
			if(length > text.length()) length = split[1].length();
			for(int i = 0; i < length; i++) {
				t = t + split[1].charAt(i);
			}
		} catch (Exception e) { return text; }
		return t;
	}
	
}
