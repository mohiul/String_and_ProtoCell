clear;
prob = 'replicator2';
%prob = 'slurm';

%results = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\xoverRatio_21_06_21\c20_m80\', prob]), '\t');
results = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_21_09_16\', prob]), '\t');

results = results(:, 1:10000);
%results = 1./(1+results);
results = 1 - results./results(:,1);
m_results = mean(results,1);
indices = 1:10000;
[min_results, I_results] = max(results, [], 1);
plot(indices, m_results,'-', indices, results(I_results(end), :), '-.');
xlim([-50 10000]);
ylim([-0.05 1.05]);
title('Evolution of a Replicator');
xlabel('Number of Generations');
ylabel('Average and Best Fitness of 50 executions');
legend('Average Fitness', 'Best Fitness');
