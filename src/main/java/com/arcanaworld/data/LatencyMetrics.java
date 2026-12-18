package com.arcanaworld.data;

import java.util.*;

/** Bounded diagnostic samples; percentile calculation occurs only when a report is requested. */
public final class LatencyMetrics {
    public record Summary(long count,int retained,double meanMs,double p95Ms,double p99Ms,double maxMs) {}
    private static final class Samples {long count,total,max;final ArrayDeque<Long> recent=new ArrayDeque<>();}
    private static final Map<String,Samples> channels=new TreeMap<>();
    public static synchronized void record(String channel,long nanos){
        var s=channels.computeIfAbsent(channel,k->new Samples());s.count++;s.total+=nanos;s.max=Math.max(s.max,nanos);
        if(s.recent.size()==4096)s.recent.removeFirst();s.recent.addLast(nanos);
    }
    public static synchronized Map<String,Summary> snapshot(){
        var result=new TreeMap<String,Summary>();channels.forEach((name,s)->{
            var values=s.recent.stream().mapToLong(Long::longValue).sorted().toArray();
            result.put(name,new Summary(s.count,values.length,s.total/1e6/s.count,values[(int)Math.ceil(values.length*.95)-1]/1e6,values[(int)Math.ceil(values.length*.99)-1]/1e6,s.max/1e6));
        });return Collections.unmodifiableMap(result);
    }
    private LatencyMetrics(){}
}
