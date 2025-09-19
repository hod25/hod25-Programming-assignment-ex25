package test;

import java.util.List;

public class GoodCode {

	public static int getMaxLength(List<Integer> vs){
		if (vs.isEmpty()) return 0;
		int max = 1, curr = 1;
		int prev = vs.get(0);
		for (int i = 1; i < vs.size(); i++) {
			int val = vs.get(i);
			if (val == prev) {
				curr++;
			} else {
				if (curr > max) max = curr;
				curr = 1;
				prev = val;
			}
		}
		if (curr > max) max = curr;
		return max;
	}
}
