clear;

results_repl = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_21_09_16\', 'replicator2']), '\t');
results_transl = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_21_09_16\cedar\results_21_09_16\txt\', 'translator']), '\t');
results_transp = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_05_04_2021\transporter-2\', 'slurm']), '\t');
results_info_transp = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_11_04_2021\', 'slurm']), '\t');
results_transf = dlmread(strcat(['C:\Users\mohiu\PhdResearch\Protocell\resultString4\results_05_04_2021\transformer-2\', 'slurm']), '\t');

results_transp = results_transp(:, 1:1000);
results_transp = 1 - results_transp./76;
m_results_transp = mean(results_transp,1);

results_info_transp = results_info_transp(:, 1:3000);
results_info_transp = 1 - results_info_transp./327;
m_results_info_transp = mean(results_info_transp,1);

results_transf = results_transf(:, 1:4000);
results_transf = 1 - results_transf./966;
m_results_transf = mean(results_transf,1);

results_repl = results_repl(:, 1:10000);
results_repl = 1 - results_repl./results_repl(:,1);
m_results_repl = mean(results_repl,1);

results_transl = results_transl(:, 1:10000);
results_transl = 1 - results_transl./results_transl(:,1);
m_results_transl = mean(results_transl,1);

indices_repl = 1:10000;
indices_transl = 1:10000;
indices_transp = 1:1000;
indices_info_transp = 1:3000;
indices_transf = 1:4000;

plot(indices_transp, m_results_transp, '-.', ...
    indices_info_transp, m_results_info_transp, ':', ...
    indices_transf, m_results_transf,'-', ...    
    indices_repl, m_results_repl, '--', ...
    indices_transl, m_results_transl, '--');
ylim([-0.05 1.05]);
xlim([-50 10000]);
title('Average Fitness Evolution of Ribozymes');
xlabel('Number of Generations');
ylabel('Average Fitness of 50 executions');
legend('Mass Transporter', 'Information Transporter', 'Transformer', 'Replicator', 'Translator');
%legend('Mass Transporter', 'Information Transporter', 'Transformer');

figure;
[min_results_repl, I_results_repl] = max(results_repl, [], 1);
[min_results_transp, I_results_transp] = max(results_transp, [], 1);
[min_results_info_transp, I_results_info_transp] = max(results_info_transp, [], 1);
[min_results_transf, I_results_transf] = max(results_transf, [], 1);
[min_results_transl, I_results_transl] = max(results_transl, [], 1);

plot(indices_transp, results_transp(I_results_transp(end), :), '-.', ...
    indices_info_transp, results_info_transp(I_results_info_transp(end), :), ':', ...
    indices_transf, results_transf(I_results_transf(end), :), '-', ...
    indices_repl, results_repl(I_results_repl(end), :), '--', ...
    indices_transl, results_transl(I_results_transl(end), :), '--');

ylim([-0.05 1.05]);
xlim([-50 10000]);
title('Best Fitness Evolution of Ribozymes');
xlabel('Number of Generations');
ylabel('Best Fitness of 50 executions');
legend('Mass Transporter', 'Information Transporter', 'Transformer', 'Replicator', 'Translator');
%legend('Mass Transporter', 'Information Transporter', 'Transformer');
