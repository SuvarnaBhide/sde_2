package com.dsa.arrays_hashmaps;

import java.util.Arrays;

public class ProductOfArrayExceptSelf {

    public int[] productExceptSelf(int[] nums) {
        int n = nums.length;
        int[] res = new int[n];

        int left = 1;
        for(int i = 0; i < n; i++) {
            res[i] = left;
            left *= nums[i];
        }

        int right = 1;
        for(int i = n-1; i >= 0; i--) {
            res[i] *= right;
            right *= nums[i];
        }

        return res;
    }

    void main() {
        int[] nums = new int[] {1,2,4,6};
        int[] res = productExceptSelf(nums);
        System.out.println(Arrays.toString(res));
    }
}
