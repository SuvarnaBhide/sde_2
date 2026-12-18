package com.dsa.two_pointers;

import java.util.*;

public class ThreeSum {
    public List<List<Integer>> threeSum(int[] nums) {
        List<List<Integer>> res = new ArrayList<>();
        Arrays.sort(nums);
        int n = nums.length;

        for(int i = 0; i < n - 2; i++) {
            if (nums[i] > 0) break;
            if (i > 0 && nums[i] == nums[i-1]) {
                i++; continue;
            }
            int j = i+1, k = n-1;
            while(j < k) {
                int sum = nums[i] + nums[j] + nums[k];
                if (sum < 0) j++;
                else if (sum > 0) k--;
                else {
                    res.add(Arrays.asList(nums[i], nums[j], nums[k]));
                    j++; k--;
                    while(j < k && nums[j] == nums[j-1]) j++;
                }
            }
        }
        return res;
    }

    void main() {
        int[] nums = new int[]{0,1,1};
        System.out.println(threeSum(nums));
    }
}
