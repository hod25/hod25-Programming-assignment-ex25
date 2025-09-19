package test;

import java.util.concurrent.RecursiveTask;

public class Q2 extends RecursiveTask<Integer> {
	private final int[] arr;
	private final int from, to;

	public Q2(int[] arr) {
		this(arr, 0, arr.length);
	}

	private Q2(int[] arr, int from, int to) {
		this.arr = arr;
		this.from = from;
		this.to = to;
	}

	@Override
	protected Integer compute() {
		int len = to - from;
		if (len == 1) {
			return arr[from] % 2 != 0 ? 1 : 0;
		}
		int mid = from + len / 2;
		Q2 rightTask = new Q2(arr, mid, to);
		rightTask.fork();
		Q2 leftTask = new Q2(arr, from, mid);
		int leftResult = leftTask.compute();
		int rightResult = rightTask.join();
		return leftResult + rightResult;
	}
}
