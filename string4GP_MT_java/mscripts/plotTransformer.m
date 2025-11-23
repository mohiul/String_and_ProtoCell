clear;
%prob = 'transformer';
prob = 'slurm';

results = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_05_04_2021\transformer-2\', prob]), '\t');
results = results(:, 1:4000);
%results = 1./(1+results);
results = 1 - results./966;
m_results = mean(results,1);
indices = 1:4000;
[min_results, I_results] = max(results, [], 1);
plot(indices, m_results,'-', indices, results(I_results(end), :), '-.');
xlim([-50 4000]);
ylim([-0.05 1.05]);
title('Evolution of a Transformer');
xlabel('Number of Generations');
ylabel('Average and Best Fitness of 50 executions');
legend('Average Fitness', 'Best Fitness');
