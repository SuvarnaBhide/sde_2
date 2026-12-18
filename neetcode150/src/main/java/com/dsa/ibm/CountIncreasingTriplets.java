package com.dsa.ibm;

public class CountIncreasingTriplets {
    public long countIncreasingTriplets(int[] nums) {
        int n = nums.length;
        long count = 0;

        for (int j = 1; j < n - 1; j++) {
            int left = 0, right = 0;
            for (int i = 0; i < j; i++)
                if (nums[i] < nums[j]) left++;
            for (int k = j + 1; k < n; k++)
                if (nums[k] > nums[j]) right++;
            count += (long) left * right;
        }
        return count;
    }
    void main() {
        System.out.println(countIncreasingTriplets(new int[]{3,1,4,5}));
        System.out.println(countIncreasingTriplets(new int[]{1,2,3,4,1}));
    }
}
